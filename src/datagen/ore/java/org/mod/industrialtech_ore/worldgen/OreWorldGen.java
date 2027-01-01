package org.mod.industrialtech_ore.worldgen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.ModMaterial;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.List;

/**
 * Генерация руд в мире (свои материалы; замена ванильных руд — в VanillaOreGen). Для каждой руды создаются 3 вещи (datagen пишет их в data/industrialtech_ore/...):
 *  1. configured_feature — ЧТО ставить: какой блок, в какой камень, размер жилы;
 *  2. placed_feature     — ГДЕ: сколько жил на чанк и на какой высоте;
 *  3. biome_modifier     — В КАКИХ биомах: обычный мир / Незер / Энд.
 */
public final class OreWorldGen {

    /** Настройки жилы. */
    public record Settings(int veinSize, int veinsPerChunk, int minY, int maxY) {
    }

    private OreWorldGen() {
    }

    /**
     * Настройки по умолчанию для руд мода. Материалов ~45, поэтому жил на чанк мало:
     * 45 материалов × 2 жилы = ~90 жил на чанк только в камне (у ванили всего ~150 на все руды).
     * Хочешь руду чаще/реже — добавь исключение по образцу урана.
     */
    public static Settings settings(OreType type, ModMaterial material) {
        // Пример исключения: уран — маленькие редкие жилы глубоко
        if (material == ModMaterial.URANIUM) return new Settings(4, 1, -64, 0);

        return switch (type) {
            //                           размер, жил/чанк, minY, maxY
            case STONE     -> new Settings(7, 2, 0, 96);
            case DEEPSLATE -> new Settings(7, 2, -64, 8);
            case NETHER    -> new Settings(8, 2, 10, 117);
            case END       -> new Settings(8, 2, 10, 80);
        };
    }

    /** Какой камень заменяет руда. */
    private static RuleTest replaces(OreType type) {
        return switch (type) {
            case STONE -> new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
            case DEEPSLATE -> new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
            case NETHER -> new BlockMatchTest(Blocks.NETHERRACK);
            case END -> new BlockMatchTest(Blocks.END_STONE);
        };
    }

    /** В каких биомах. */
    private static TagKey<Biome> biomes(OreType type) {
        return switch (type) {
            case STONE, DEEPSLATE -> BiomeTags.IS_OVERWORLD;
            case NETHER -> BiomeTags.IS_NETHER;
            case END -> BiomeTags.IS_END;
        };
    }

    // ===================== bootstrap-методы для datagen =====================

    public static void configured(BootstapContext<ConfiguredFeature<?, ?>> ctx) {
        for (OreType type : OreType.values()) {
            ModOres.of(type).forEach((material, block) -> {
                if (VanillaOres.replaces(material, type)) return; // эти — в VanillaOreGen
                Block ore = block.get();
                FeatureUtils.register(ctx, configuredKey(type, material), Feature.ORE,
                        new OreConfiguration(
                                List.of(OreConfiguration.target(replaces(type), ore.defaultBlockState())),
                                settings(type, material).veinSize()));
            });
        }
        VanillaOreGen.configured(ctx);
    }

    public static void placed(BootstapContext<PlacedFeature> ctx) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = ctx.lookup(Registries.CONFIGURED_FEATURE);
        for (OreType type : OreType.values()) {
            for (ModMaterial material : ModOres.of(type).keySet()) {
                if (VanillaOres.replaces(material, type)) continue;
                Settings s = settings(type, material);
                PlacementUtils.register(ctx, placedKey(type, material),
                        configured.getOrThrow(configuredKey(type, material)),
                        List.of(
                                CountPlacement.of(s.veinsPerChunk()),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(s.minY()), VerticalAnchor.absolute(s.maxY())),
                                BiomeFilter.biome()));
            }
        }
        VanillaOreGen.placed(ctx);
    }

    public static void biomeModifiers(BootstapContext<BiomeModifier> ctx) {
        HolderGetter<PlacedFeature> placed = ctx.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Biome> biomes = ctx.lookup(Registries.BIOME);
        for (OreType type : OreType.values()) {
            for (ModMaterial material : ModOres.of(type).keySet()) {
                if (VanillaOres.replaces(material, type)) continue;
                ctx.register(
                        ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, rl("add_" + type.blockName(material))),
                        new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                                biomes.getOrThrow(biomes(type)),
                                HolderSet.direct(placed.getOrThrow(placedKey(type, material))),
                                GenerationStep.Decoration.UNDERGROUND_ORES));
            }
        }
        VanillaOreGen.biomeModifiers(ctx);
    }

    // ===================== ключи =====================

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(OreType type, ModMaterial m) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, rl(type.blockName(m)));
    }

    private static ResourceKey<PlacedFeature> placedKey(OreType type, ModMaterial m) {
        return ResourceKey.create(Registries.PLACED_FEATURE, rl(type.blockName(m)));
    }

    private static ResourceLocation rl(String path) {
        return Industrialtech_ore.makeId(path);
    }
}
