package org.mod.industrialtech_ore.providers.models;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.core.material.ModMaterial;

/**
 * Из каких текстур собирается модель руды. На материал нужно две картинки (textures/block/...):
 *   ores/tin_ore.png      — руда в обычном камне (рисуешь ты)
 *   overlays/tin_ore.png  — только пятна руды на прозрачном фоне
 *
 *   tin_ore            = ores/tin_ore.png               (+ светящиеся пятна, если включён Fusion)
 *   deepslate_tin_ore  = minecraft:block/deepslate  + пятна
 *   nether_tin_ore     = minecraft:block/netherrack + пятна
 *   end_tin_ore        = minecraft:block/end_stone  + пятна
 */
public final class OreTextures {

    /**
     * @param stone    нижний слой, бока
     * @param stoneTop нижний слой, верх/низ
     * @param overlay  верхний слой с пятнами (null — модель из одного слоя)
     * @param problem  чего не хватает (null — всё есть), для WARN в логе
     */
    public record Ore(ResourceLocation stone, ResourceLocation stoneTop,
                      @Nullable ResourceLocation overlay, @Nullable String problem) {
    }

    private final ExistingFileHelper files;

    public OreTextures(ExistingFileHelper files) {
        this.files = files;
    }

    public Ore ore(OreType type, ModMaterial material) {
        String name = material.getName() + "_ore";          // tin_ore
        ResourceLocation drawn = find("ores", name);        // ores/tin_ore.png
        ResourceLocation spots = find("overlays", name);    // overlays/tin_ore.png

        if (type == OreType.STONE) {
            if (drawn == null) {
                // нарисованной руды нет -> собираем как остальные: камень + пятна
                return spots != null
                        ? new Ore(type.stoneTexture(), type.stoneTopTexture(), spots, null)
                        : new Ore(type.stoneTexture(), type.stoneTopTexture(), null, "нет ores/" + name + ".png");
            }
            // пятна уже есть в текстуре; второй слой нужен только для свечения
            return new Ore(drawn, drawn, OreSetup.FUSION_EMISSIVE ? spots : null, null);
        }

        if (spots != null) {
            return new Ore(type.stoneTexture(), type.stoneTopTexture(), spots, null);
        }
        // пятен нет: лучше показать обычную руду, чем пустой камень
        return drawn != null
                ? new Ore(drawn, drawn, null, "нет overlays/" + name + ".png, взята обычная руда")
                : new Ore(type.stoneTexture(), type.stoneTopTexture(), null, "нет ни ores/, ни overlays/" + name + ".png");
    }

    /** block/<folder>/<file>.png мода или null. */
    @Nullable
    public ResourceLocation find(String folder, String file) {
        ResourceLocation tex = Industrialtech_ore.makeId("block/" + folder + "/" + file);
        return files.exists(tex, PackType.CLIENT_RESOURCES, ".png", "textures") ? tex : null;
    }
}
