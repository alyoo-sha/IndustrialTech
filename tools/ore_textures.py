#!/usr/bin/env python3
"""
Генератор текстур руд (deepslate / nether / end) из обычной руды.

Как были сделаны текстуры в моде (проверено попиксельно):
    nether_aluminium_ore.png = netherrack.png + "пятна руды" из aluminium_ore.png
    deepslate_aluminium_ore  = deepslate.png  + те же пятна
    end_aluminium_ore        = end_stone.png  + те же пятна
То есть рисуется ОДНА обычная руда, а остальные три — это те же пятна руды,
наложенные на другой камень. Этот скрипт делает это автоматически.

Откуда берутся "пятна руды" (маска) для материала, по приоритету:
  1. tools/ore_overlays/<material>.png  — нарисованный вручную слой (прозрачный фон).
  2. Уже нарисованный вручную вариант (например nether_<m>_ore.png): маска = разница с базовым камнем.
  3. Автоматически из ores/<m>_ore.png: пиксели, которые не похожи на серый камень
     (цветные, или заметно светлее/темнее камня).

Запуск (из корня проекта, нужен Pillow: pip install pillow):
    python tools/ore_textures.py               # создать недостающие текстуры
    python tools/ore_textures.py --dry-run     # только показать, что будет сделано
    python tools/ore_textures.py --preview     # + картинка tools/ore_preview.png для проверки
    python tools/ore_textures.py --dump-overlays  # сохранить маски в tools/ore_overlays/ для ручной правки
    python tools/ore_textures.py --force       # перезаписать даже существующие (кроме ручных!)

Существующие файлы НЕ перезаписываются без --force. После запуска выполни ./gradlew runData.
"""
import argparse
import colorsys
import re
import shutil
from pathlib import Path

from PIL import Image

MOD_ID = "yourmod"   # <- ЗАМЕНИ на id своего мода

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / f"src/ore/resources/assets/{MOD_ID}/textures/block"
MATERIAL_JAVA = next((ROOT / "src/ore/java").rglob("ModMaterial.java"), None)
OVERLAYS = ROOT / "tools/ore_overlays"
# Для ванильных материалов (iron, gold, diamond...) своей обычной руды в моде нет.
# Скопируй сюда iron_ore.png, gold_ore.png, diamond_ore.png, emerald_ore.png, redstone_ore.png,
# lapis_ore.png, coal_ore.png из .minecraft/versions/1.20.1/1.20.1.jar (assets/minecraft/textures/block/).
# В мод они не попадут — нужны только как источник "пятен руды".
VANILLA = ROOT / "tools/vanilla_ores"

# Тип руды -> (форма в ModMaterial, папка, имя файла, базовый камень)
VARIANTS = {
    "DEEPSLATE_ORE": ("deepslate_ores", "deepslate_{m}_ore.png", "deepslate.png"),
    "DEEPSLATE_TOP": ("deepslate_ores", "deepslate_top_{m}_ore.png", "deepslate_top.png"),
    "NETHER_ORE": ("nether_ores", "nether_{m}_ore.png", "netherrack.png"),
    "END_ORE": ("end_ores", "end_{m}_ore.png", "end_stone.png"),
}

# Файлы, названные не так, как материал в коде: имя_файла -> имя_в_ModMaterial
ALIASES = {}

# Порог для автоматической маски
SATURATION = 0.07      # насколько цветным должен быть пиксель, чтобы считаться рудой
STONE_LUM = (98, 150)  # диапазон яркости обычного камня (0..255)


def read_materials():
    """Читает ModMaterial.java: {'aluminium': {'ORE', 'NETHER_ORE', ...}}"""
    if MATERIAL_JAVA is None:
        raise SystemExit("Не нашёл ModMaterial.java в src/main/java")
    text = MATERIAL_JAVA.read_text(encoding="utf-8")
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    text = re.sub(r"//[^\n]*", "", text)
    body = text.split("public enum ModMaterial", 1)[1]
    result = {}
    for name, forms in re.findall(r"^\s*([A-Z][A-Z0-9_]*)\s*\(([A-Z_,\s]*)\)\s*[,;]", body, flags=re.M):
        result[name.lower()] = {f.strip() for f in forms.split(",") if f.strip()}
    return result


def load(path):
    return Image.open(path).convert("RGBA")


def fix_names(dry):
    """Переименования: vanady -> vanadium и т.п., плюс nether_/end_ файлы, лежащие в папке ores/."""
    actions = []
    for folder in ["ores"]:
        for f in sorted((TEX / folder).glob("*.png")):
            for wrong, right in ALIASES.items():
                if f"_{wrong}" in f.stem or f.stem.startswith(wrong):
                    target = f.with_name(f.name.replace(wrong, right))
                    if not target.exists():
                        actions.append((f, target))
    for f in sorted((TEX / "ores").glob("*.png")):
        for prefix, folder in [("nether_", "nether_ores"), ("end_", "end_ores")]:
            if f.name.startswith(prefix):
                target = TEX / folder / f.name
                if not target.exists():
                    actions.append((f, target))
    for src, dst in actions:
        print(f"  копия  {src.relative_to(TEX)} -> {dst.relative_to(TEX)}")
        if not dry:
            shutil.copy2(src, dst)
    return len(actions)


def mask_from_overlay(m):
    p = OVERLAYS / f"{m}.png"
    if not p.exists():
        return None
    img = load(p)
    return [px[3] > 0 for px in img.getdata()], img


def mask_from_variant(m):
    """Если какой-то вариант нарисован вручную — точная маска = отличие от базового камня."""
    for form, (folder, pattern, base) in VARIANTS.items():
        variant = TEX / folder / pattern.format(m=m)
        base_p = TEX / folder / base
        if variant.exists() and base_p.exists():
            v, b = load(variant), load(base_p)
            mask = [a != c for a, c in zip(v.getdata(), b.getdata())]
            if 0 < sum(mask) < 256:
                return mask, v
    return None


def mask_auto(ore):
    mask = []
    for r, g, b, a in ore.getdata():
        _, s, _ = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
        lum = (r + g + b) / 3
        mask.append(a > 0 and (s > SATURATION or lum < STONE_LUM[0] or lum > STONE_LUM[1]))
    return mask


def get_mask(m, ore):
    """Возвращает (маска, картинка-источник цветов, откуда взята)."""
    r = mask_from_overlay(m)
    if r:
        return r[0], r[1], "overlay"
    r = mask_from_variant(m)
    if r:
        return r[0], r[1], "вариант"
    return mask_auto(ore), ore, "авто"


def compose(base, mask, colors):
    out = base.copy()
    px_out, px_col = out.load(), colors.load()
    w = base.width
    for i, on in enumerate(mask):
        if on:
            x, y = i % w, i // w
            px_out[x, y] = px_col[x, y]
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--force", action="store_true")
    ap.add_argument("--preview", action="store_true")
    ap.add_argument("--dump-overlays", action="store_true")
    args = ap.parse_args()

    print("1) Исправляю имена файлов")
    fix_names(args.dry_run)

    materials = read_materials()
    bases = {}
    for form, (folder, _, base) in VARIANTS.items():
        p = TEX / folder / base
        if not p.exists():
            raise SystemExit(f"Нет базовой текстуры {p}\n"
                             f"Скопируй deepslate.png, deepslate_top.png, netherrack.png, end_stone.png из jar игры "
                             f"(assets/minecraft/textures/block/) в папки deepslate_ores/, nether_ores/, end_ores/.")
        bases[form] = load(p)

    print("2) Генерирую варианты руд")
    created, missing_src, preview_rows = 0, [], []
    for m, forms in materials.items():
        wanted = [f for f in ("DEEPSLATE_ORE", "NETHER_ORE", "END_ORE") if f in forms]
        if "DEEPSLATE_ORE" in wanted:
            wanted.append("DEEPSLATE_TOP")
        if not args.force:
            wanted = [f for f in wanted
                      if not (TEX / VARIANTS[f][0] / VARIANTS[f][1].format(m=m)).exists()]
        if not wanted:
            continue
        ore_path = TEX / "ores" / f"{m}_ore.png"
        if not ore_path.exists():
            ore_path = VANILLA / f"{m}_ore.png"
        if not ore_path.exists():
            missing_src.append(m)
            continue

        ore = load(ore_path)
        mask, colors, how = get_mask(m, ore)
        row = [ore]

        if args.dump_overlays and not args.dry_run:
            OVERLAYS.mkdir(parents=True, exist_ok=True)
            ov = Image.new("RGBA", ore.size, (0, 0, 0, 0))
            ov = compose(ov, mask, colors)
            ov.save(OVERLAYS / f"{m}.png")

        for form in wanted:
            folder, pattern, _ = VARIANTS[form]
            target = TEX / folder / pattern.format(m=m)
            hand_made = how == "вариант" and target.exists()
            img = compose(bases[form], mask, colors)
            row.append(load(target) if target.exists() and not args.force else img)
            if target.exists() and (not args.force or hand_made):
                continue
            print(f"  [{how:7}] {target.relative_to(TEX)}  ({sum(mask)} пикс. руды)")
            created += 1
            if not args.dry_run:
                img.save(target)
        preview_rows.append((m, row))

    if missing_src:
        print("\nНет обычной текстуры ores/<m>_ore.png (нарисуй её, а для ванильных — положи в tools/vanilla_ores/):",
              ", ".join(missing_src))
    print(f"\nГотово: {'будет создано' if args.dry_run else 'создано'} {created} файлов.")

    if args.preview and preview_rows:
        s, cols = 64, max(len(r) for _, r in preview_rows)
        sheet = Image.new("RGBA", (s * cols, s * len(preview_rows)), (30, 30, 30, 255))
        for y, (_, row) in enumerate(preview_rows):
            for x, img in enumerate(row):
                sheet.paste(img.resize((s, s), Image.NEAREST), (x * s, y * s))
        out = ROOT / "tools/ore_preview.png"
        sheet.save(out)
        print("Превью:", out, "(столбцы: обычная | deepslate | nether | end | deepslate_top)")


if __name__ == "__main__":
    main()
