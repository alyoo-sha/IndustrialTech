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
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.level.block.Block;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static net.minecraft.world.level.levelgen.VerticalAnchor.*;

/**
 * Замена ванильной генерации руд.
 *
 * <ol>
 *   <li>biome modifier forge:remove_features убирает ванильные placed features из тега
 *       {@link #REMOVED_VANILLA} (список — в {@link VanillaOreRemovalTags});</li>
 *   <li>вместо них добавляются такие же жилы (размер, количество, высоты, биомы как в 1.20.1),
 *       но из блоков мода.</li>
 * </ol>
 */
public final class VanillaOreGen {

    /** Тег ванильных placed features, которые удаляются. */
    public static final TagKey<PlacedFeature> REMOVED_VANILLA =
            TagKey.create(Registries.PLACED_FEATURE, Industrialtech_ore.makeId(Industrialtech_ore.MOD_ID, "removed_vanilla_ores"));

    /** Одна ванильная жила, которую повторяем блоками мода. */
    record Vein(String vanillaId, VanillaOres ore, boolean nether, int size, float discard,
                List<PlacementModifier> placement, Function<HolderGetter<Biome>, HolderSet<Biome>> biomes) {
    }

    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> OVERWORLD = b -> b.getOrThrow(BiomeTags.IS_OVERWORLD);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> NETHER = b -> b.getOrThrow(BiomeTags.IS_NETHER);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> BADLANDS = b -> b.getOrThrow(BiomeTags.IS_BADLANDS);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> MOUNTAINS = b -> b.getOrThrow(BiomeTags.IS_MOUNTAIN);
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> DRIPSTONE = b -> HolderSet.direct(b.getOrThrow(Biomes.DRIPSTONE_CAVES));
    private static final Function<HolderGetter<Biome>, HolderSet<Biome>> DELTAS = b -> HolderSet.direct(b.getOrThrow(Biomes.BASALT_DELTAS));

    /** Таблица как в ванильных OrePlacements / OreFeatures (1.20.1). */
    static final List<Vein> VEINS = List.of(
            // id ванильной жилы    руда                 незер  размер выброс  размещение
            new Vein("ore_coal_upper",     VanillaOres.COAL,     false, 17, 0.0F, common(30, HeightRangePlacement.uniform(absolute(136), top())), OVERWORLD),
            new Vein("ore_coal_lower",     VanillaOres.COAL,     false, 17, 0.5F, common(20, HeightRangePlacement.triangle(absolute(0), absolute(192))), OVERWORLD),
            new Vein("ore_iron_upper",     VanillaOres.IRON,     false, 9,  0.0F, common(90, HeightRangePlacement.triangle(absolute(80), absolute(384))), OVERWORLD),
            new Vein("ore_iron_middle",    VanillaOres.IRON,     false, 9,  0.0F, common(10, HeightRangePlacement.triangle(absolute(-24), absolute(56))), OVERWORLD),
            new Vein("ore_iron_small",     VanillaOres.IRON,     false, 4,  0.0F, common(10, HeightRangePlacement.uniform(bottom(), absolute(72))), OVERWORLD),
            new Vein("ore_gold_extra",     VanillaOres.GOLD,     false, 9,  0.0F, common(50, HeightRangePlacement.uniform(absolute(32), absolute(256))), BADLANDS),
            new Vein("ore_gold",           VanillaOres.GOLD,     false, 9,  0.5F, common(4, HeightRangePlacement.triangle(absolute(-64), absolute(32))), OVERWORLD),
            new Vein("ore_gold_lower",     VanillaOres.GOLD,     false, 9,  0.5F, List.of(CountPlacement.of(UniformInt.of(0, 1)), InSquarePlacement.spread(),
                    HeightRangePlacement.uniform(absolute(-64), absolute(-48)), BiomeFilter.biome()), OVERWORLD),
            new Vein("ore_redstone",       VanillaOres.REDSTONE, false, 8,  0.0F, common(4, HeightRangePlacement.uniform(bottom(), absolute(15))), OVERWORLD),
            new Vein("ore_redstone_lower", VanillaOres.REDSTONE, false, 8,  0.0F, common(8, HeightRangePlacement.triangle(aboveBottom(-32), aboveBottom(32))), OVERWORLD),
            new Vein("ore_diamond",        VanillaOres.DIAMOND,  false, 4,  0.5F, common(7, HeightRangePlacement.triangle(aboveBottom(-80), aboveBottom(80))), OVERWORLD),
            new Vein("ore_diamond_medium", VanillaOres.DIAMOND,  false, 8,  0.5F, common(2, HeightRangePlacement.uniform(absolute(-64), absolute(-4))), OVERWORLD),
            new Vein("ore_diamond_large",  VanillaOres.DIAMOND,  false, 12, 0.7F, rare(9, HeightRangePlacement.triangle(aboveBottom(-80), aboveBottom(80))), OVERWORLD),
            new Vein("ore_diamond_buried", VanillaOres.DIAMOND,  false, 8,  1.0F, common(4, HeightRangePlacement.triangle(aboveBottom(-80), aboveBottom(80))), OVERWORLD),
            new Vein("ore_lapis",          VanillaOres.LAPIS,    false, 7,  0.0F, common(2, HeightRangePlacement.triangle(absolute(-32), absolute(32))), OVERWORLD),
            new Vein("ore_lapis_buried",   VanillaOres.LAPIS,    false, 7,  1.0F, common(4, HeightRangePlacement.uniform(bottom(), absolute(64))), OVERWORLD),
            new Vein("ore_emerald",        VanillaOres.EMERALD,  false, 3,  0.0F, common(100, HeightRangePlacement.triangle(absolute(-16), absolute(480))), MOUNTAINS),
            new Vein("ore_copper",         VanillaOres.COPPER,   false, 10, 0.0F, common(16, HeightRangePlacement.triangle(absolute(-16), absolute(112))), OVERWORLD),
            new Vein("ore_copper_large",   VanillaOres.COPPER,   false, 20, 0.0F, common(16, HeightRangePlacement.triangle(absolute(-16), absolute(112))), DRIPSTONE),
            new Vein("ore_gold_nether",    VanillaOres.GOLD,     true,  10, 0.0F, common(10, HeightRangePlacement.uniform(aboveBottom(10), belowTop(10))), NETHER),
            new Vein("ore_quartz_nether",  VanillaOres.QUARTZ,   true,  14, 0.0F, common(16, HeightRangePlacement.uniform(aboveBottom(10), belowTop(10))), NETHER),
            new Vein("ore_gold_deltas",    VanillaOres.GOLD,     true,  10, 0.0F, common(20, HeightRangePlacement.uniform(aboveBottom(10), belowTop(10))), DELTAS),
            new Vein("ore_quartz_deltas",  VanillaOres.QUARTZ,   true,  14, 0.0F, common(32, HeightRangePlacement.uniform(aboveBottom(10), belowTop(10))), DELTAS)
    );

    private VanillaOreGen() {
    }

    private static List<PlacementModifier> common(int count, PlacementModifier height) {
        return List.of(CountPlacement.of(count), InSquarePlacement.spread(), height, BiomeFilter.biome());
    }

    private static List<PlacementModifier> rare(int chance, PlacementModifier height) {
        return List.of(RarityFilter.onAverageOnceEvery(chance), InSquarePlacement.spread(), height, BiomeFilter.biome());
    }

    /** Какие блоки ставит жила: руда мода в камне + руда мода в сланце (или в незераке). */
    private static List<TargetBlockState> targets(Vein v) {
        List<TargetBlockState> list = new ArrayList<>();
        if (v.nether()) {
            add(list, new BlockMatchTest(Blocks.NETHERRACK), v, OreType.NETHER);
        } else {
            add(list, new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), v, OreType.STONE);
            add(list, new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), v, OreType.DEEPSLATE);
        }
        return list;
    }

    private static void add(List<TargetBlockState> list, net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest rule,
                            Vein v, OreType type) {
        RegistryObject<Block> ore = ModOres.get(type, v.ore().material());
        if (ore != null) list.add(OreConfiguration.target(rule, ore.get().defaultBlockState()));
    }

    // ===================== bootstrap (вызываются из OreWorldGen) =====================

    static void configured(BootstapContext<ConfiguredFeature<?, ?>> ctx) {
        for (Vein v : VEINS) {
            List<TargetBlockState> targets = targets(v);
            if (targets.isEmpty()) continue;
            FeatureUtils.register(ctx, configuredKey(v), Feature.ORE, new OreConfiguration(targets, v.size(), v.discard()));
        }
    }

    static void placed(BootstapContext<PlacedFeature> ctx) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = ctx.lookup(Registries.CONFIGURED_FEATURE);
        for (Vein v : VEINS) {
            if (targets(v).isEmpty()) continue;
            PlacementUtils.register(ctx, placedKey(v), configured.getOrThrow(configuredKey(v)), v.placement());
        }
    }

    static void biomeModifiers(BootstapContext<BiomeModifier> ctx) {
        HolderGetter<PlacedFeature> placed = ctx.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Biome> biomes = ctx.lookup(Registries.BIOME);
        Set<GenerationStep.Decoration> ores = Set.of(GenerationStep.Decoration.UNDERGROUND_ORES);

        // 1. убрать ванильные руды
        ctx.register(modifierKey("remove_vanilla_ores_overworld"), new ForgeBiomeModifiers.RemoveFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD), placed.getOrThrow(REMOVED_VANILLA), ores));
        ctx.register(modifierKey("remove_vanilla_ores_nether"), new ForgeBiomeModifiers.RemoveFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_NETHER), placed.getOrThrow(REMOVED_VANILLA), ores));

        // 2. добавить такие же жилы из блоков мода
        for (Vein v : VEINS) {
            if (targets(v).isEmpty()) continue;
            ctx.register(modifierKey("add_" + v.vanillaId()), new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                    v.biomes().apply(biomes), HolderSet.direct(placed.getOrThrow(placedKey(v))),
                    GenerationStep.Decoration.UNDERGROUND_ORES));
        }
    }

    /** Какие ванильные жилы удаляются (только те, чью руду мод действительно заменяет). */
    static List<ResourceLocation> removedVanillaIds() {
        return VEINS.stream()
                .filter(v -> !targets(v).isEmpty())
                .map(v -> Industrialtech_ore.makeId("minecraft", v.vanillaId()))
                .toList();
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(Vein v) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Industrialtech_ore.makeId(v.vanillaId()));
    }

    private static ResourceKey<PlacedFeature> placedKey(Vein v) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Industrialtech_ore.makeId(v.vanillaId()));
    }

    private static ResourceKey<BiomeModifier> modifierKey(String name) {
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, Industrialtech_ore.makeId(name));
    }
}
