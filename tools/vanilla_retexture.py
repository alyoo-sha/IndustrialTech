#!/usr/bin/env python3
"""
Текстуры для руд мода, которые ЗАМЕНЯЮТ ванильные (iron_ore, deepslate_iron_ore, nether_gold_ore...).

  iron_ore            = твой stone.png      + пятна железа из ванильной iron_ore.png
  deepslate_iron_ore  = твой deepslate.png  + пятна из ванильной deepslate_iron_ore.png
  nether_gold_ore     = твой netherrack.png + пятна из ванильной nether_gold_ore.png
  ...и так для всех ванильных руд.

По умолчанию результат пишется в текстуры блоков мода:
  assets/<modid>/textures/block/ores/iron_ore.png
  assets/<modid>/textures/block/deepslate_ores/deepslate_iron_ore.png
  assets/<modid>/textures/block/nether_ores/nether_gold_ore.png
С --target minecraft — в assets/minecraft/... (подмена текстур самих ванильных блоков, как ресурспак).

Пятна руды берутся точно: ванильная руда минус ванильный камень (попиксельно).

Твои базовые текстуры (в assets/<modid>/textures/block/):
  ores/stone.png
  deepslate_ores/deepslate.png        (+ deepslate_top.png, если используешь --also-stone)
  nether_ores/netherrack.png

Запуск (нужен Pillow: pip install pillow):
  python tools/vanilla_retexture.py                 # jar игры ищется сам
  python tools/vanilla_retexture.py --jar путь/к/1.20.1.jar
  python tools/vanilla_retexture.py --preview       # + tools/vanilla_preview.png (было | стало)
  python tools/vanilla_retexture.py --also-stone    # заодно заменить сам камень/сланец/незерак,
                                                    # чтобы руды не отличались от камня вокруг
  python tools/vanilla_retexture.py --target minecraft  # перекрасить сами ванильные блоки
  python tools/vanilla_retexture.py --remove        # удалить подмены в assets/minecraft
  python tools/vanilla_retexture.py --force         # перезаписать уже существующие текстуры мода
"""
import argparse
import io
import os
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/ore/resources/assets"
OUT = RES / "minecraft/textures/block"
VERSION = "1.20.1"

# твоя база -> (ванильная база, ванильные руды на ней)
GROUPS = {
    "ores/stone.png": ("stone", [
        "coal_ore", "iron_ore", "copper_ore", "gold_ore",
        "redstone_ore", "emerald_ore", "lapis_ore", "diamond_ore"]),
    "deepslate_ores/deepslate.png": ("deepslate", [
        "deepslate_coal_ore", "deepslate_iron_ore", "deepslate_copper_ore", "deepslate_gold_ore",
        "deepslate_redstone_ore", "deepslate_emerald_ore", "deepslate_lapis_ore", "deepslate_diamond_ore"]),
    "nether_ores/netherrack.png": ("netherrack", [
        "nether_gold_ore", "nether_quartz_ore"]),
}

# для --also-stone: твоя текстура -> какой ванильный блок она заменяет
STONE_OVERRIDES = {
    "ores/stone.png": "stone",
    "deepslate_ores/deepslate.png": "deepslate",
    "deepslate_ores/deepslate_top.png": "deepslate_top",
    "nether_ores/netherrack.png": "netherrack",
    "end_ores/end_stone.png": "end_stone",
}

# пиксель считается "камнем", если отличается от ванильного камня меньше чем на столько (по каждому каналу)
TOLERANCE = 12


def find_mod_textures():
    mods = [p for p in RES.iterdir() if p.is_dir() and p.name != "minecraft"] if RES.exists() else []
    for m in mods:
        if (m / "textures/block").exists():
            return m / "textures/block"
    raise SystemExit(f"Не нашёл assets/<modid>/textures/block в {RES}")


def find_jar(user_path):
    if user_path:
        return Path(user_path)
    home = Path.home()
    candidates = [
        Path(os.environ.get("APPDATA", "")) / f".minecraft/versions/{VERSION}/{VERSION}.jar",
        home / f".minecraft/versions/{VERSION}/{VERSION}.jar",
        home / f"Library/Application Support/minecraft/versions/{VERSION}/{VERSION}.jar",
    ]
    # клиент, который скачал ForgeGradle при сборке мода
    gradle = home / ".gradle/caches/forge_gradle"
    if gradle.exists():
        candidates += sorted(gradle.rglob(f"*{VERSION}*/client*.jar"))
        candidates += sorted(gradle.rglob("client-extra.jar"))
    for c in candidates:
        if c.is_file():
            return c
    raise SystemExit("Не нашёл jar Minecraft " + VERSION + ". Укажи вручную: --jar путь/к/" + VERSION + ".jar\n"
                     "(обычно %APPDATA%/.minecraft/versions/" + VERSION + "/" + VERSION + ".jar — "
                     "нужно хотя бы раз запустить эту версию в лаунчере)")


def vanilla(jar, name):
    with jar.open(f"assets/minecraft/textures/block/{name}.png") as f:
        return Image.open(io.BytesIO(f.read())).convert("RGBA")


def ore_mask(ore, stone):
    """True там, где ванильная руда отличается от ванильного камня, т.е. пятна руды."""
    mask = []
    for a, b in zip(ore.getdata(), stone.getdata()):
        mask.append(max(abs(a[i] - b[i]) for i in range(3)) > TOLERANCE)
    return mask


def compose(base, ore, mask):
    out = base.copy()
    po, pr = out.load(), ore.load()
    w = base.width
    for i, on in enumerate(mask):
        if on:
            po[i % w, i // w] = pr[i % w, i // w]
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--jar")
    ap.add_argument("--preview", action="store_true")
    ap.add_argument("--also-stone", action="store_true")
    ap.add_argument("--remove", action="store_true")
    ap.add_argument("--target", choices=["mod", "minecraft"], default="mod")
    ap.add_argument("--force", action="store_true")
    args = ap.parse_args()

    if args.remove:
        names = [n for _, (_, ores) in GROUPS.items() for n in ores] + list(STONE_OVERRIDES.values())
        removed = 0
        for n in names:
            p = OUT / f"{n}.png"
            if p.exists():
                p.unlink()
                removed += 1
        print(f"Удалено подмен: {removed}. Ванильные текстуры вернутся.")
        return

    tex = find_mod_textures()
    jar_path = find_jar(args.jar)
    print("Jar:", jar_path)
    print("Мои текстуры:", tex)
    print("Куда:", "текстуры мода" if args.target == "mod" else OUT)

    rows = []
    with zipfile.ZipFile(jar_path) as jar:
        for my_base_rel, (vanilla_base_name, ores) in GROUPS.items():
            my_base_path = tex / my_base_rel
            if not my_base_path.exists():
                print(f"  пропуск: нет {my_base_rel}")
                continue
            my_base = Image.open(my_base_path).convert("RGBA")
            v_base = vanilla(jar, vanilla_base_name)
            if my_base.size != v_base.size:
                my_base = my_base.resize(v_base.size, Image.NEAREST)

            for name in ores:
                v_ore = vanilla(jar, name)
                mask = ore_mask(v_ore, v_base)
                share = sum(mask) / len(mask)
                if share > 0.6:
                    print(f"  ВНИМАНИЕ {name}: отличается от камня на {share:.0%} пикселей — проверь превью")
                result = compose(my_base, v_ore, mask)
                if args.target == "mod":
                    dst = tex / my_base_rel.split("/")[0] / f"{name}.png"   # ores/iron_ore.png и т.д.
                else:
                    dst = OUT / f"{name}.png"
                dst.parent.mkdir(parents=True, exist_ok=True)
                if dst.exists() and args.target == "mod" and not args.force:
                    print(f"  есть, пропуск: {dst.relative_to(tex)} (--force чтобы перезаписать)")
                    rows.append((v_ore, Image.open(dst).convert("RGBA")))
                    continue
                result.save(dst)
                print(f"  {name}.png  ({sum(mask)} пикс. руды)")
                rows.append((v_ore, result))

        if args.also_stone:
            OUT.mkdir(parents=True, exist_ok=True)
            for my_rel, vanilla_name in STONE_OVERRIDES.items():
                src = tex / my_rel
                if src.exists():
                    Image.open(src).convert("RGBA").save(OUT / f"{vanilla_name}.png")
                    print(f"  {vanilla_name}.png  <- {my_rel}")

    print("\nГотово. Дальше: ./gradlew runData")
    if args.preview and rows:
        s = 64
        sheet = Image.new("RGBA", (s * 2, s * len(rows)), (30, 30, 30, 255))
        for y, (a, b) in enumerate(rows):
            sheet.paste(a.resize((s, s), Image.NEAREST), (0, y * s))
            sheet.paste(b.resize((s, s), Image.NEAREST), (s, y * s))
        p = ROOT / "tools/vanilla_preview.png"
        sheet.save(p)
        print("Превью:", p, "(слева ваниль, справа твоя версия)")


if __name__ == "__main__":
    main()
