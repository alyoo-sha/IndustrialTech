package org.mod.industrialtech_ore.core.vanilla;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.ModMaterial;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Ванильные руды, которые ЗАМЕНЯЮТСЯ рудами мода.
 *
 * <p>Для каждой: из какого ванильного блока копируются свойства (прочность, звук, свечение редстоуна),
 * сколько опыта даёт, что падает, во что плавится, каким инструментом копается, в какой ванильный тег входит.
 * Ванильная генерация этих руд удаляется (worldgen/VanillaOreGen), вместо неё ставятся блоки мода
 * с такими же жилами, высотами и биомами.
 *
 * <p>Не хочешь менять какую-то руду — удали её строку здесь и материал из ModMaterial.
 */
public enum VanillaOres {
    //       материал              обычная                     глубинная                                  незер                            опыт                                                         дроп / плавка                       инструмент                              ванильный тег
    COAL    (ModMaterial.COAL,     () -> Blocks.COAL_ORE,     () -> Blocks.DEEPSLATE_COAL_ORE,     null,                           UniformInt.of(0, 2),             () -> Items.COAL,          0.1F, null,                       BlockTags.COAL_ORES,     ItemTags.COAL_ORES),
    IRON    (ModMaterial.IRON,     () -> Blocks.IRON_ORE,     () -> Blocks.DEEPSLATE_IRON_ORE,     null,                           null,                                                   () -> Items.IRON_INGOT,    0.7F, BlockTags.NEEDS_STONE_TOOL,          BlockTags.IRON_ORES,     ItemTags.IRON_ORES),
    COPPER  (ModMaterial.COPPER,   () -> Blocks.COPPER_ORE,   () -> Blocks.DEEPSLATE_COPPER_ORE,   null,                           null,                                                   () -> Items.COPPER_INGOT,  0.7F, BlockTags.NEEDS_STONE_TOOL,          BlockTags.COPPER_ORES,   ItemTags.COPPER_ORES),
    GOLD    (ModMaterial.GOLD,     () -> Blocks.GOLD_ORE,     () -> Blocks.DEEPSLATE_GOLD_ORE,     () -> Blocks.NETHER_GOLD_ORE,          null,                                                    () -> Items.GOLD_INGOT,    1.0F, BlockTags.NEEDS_IRON_TOOL,          BlockTags.GOLD_ORES,     ItemTags.GOLD_ORES),
    REDSTONE(ModMaterial.REDSTONE, () -> Blocks.REDSTONE_ORE, () -> Blocks.DEEPSLATE_REDSTONE_ORE, null,                           UniformInt.of(1, 5),             () -> Items.REDSTONE,      0.7F, BlockTags.NEEDS_IRON_TOOL,          BlockTags.REDSTONE_ORES, ItemTags.REDSTONE_ORES),
    LAPIS   (ModMaterial.LAPIS,    () -> Blocks.LAPIS_ORE,    () -> Blocks.DEEPSLATE_LAPIS_ORE,    null,                           UniformInt.of(2, 5),             () -> Items.LAPIS_LAZULI,  0.2F, BlockTags.NEEDS_STONE_TOOL,         BlockTags.LAPIS_ORES,    ItemTags.LAPIS_ORES),
    DIAMOND (ModMaterial.DIAMOND,  () -> Blocks.DIAMOND_ORE,  () -> Blocks.DEEPSLATE_DIAMOND_ORE,  null,                           UniformInt.of(3, 7),             () -> Items.DIAMOND,       1.0F, BlockTags.NEEDS_IRON_TOOL,          BlockTags.DIAMOND_ORES,  ItemTags.DIAMOND_ORES),
    EMERALD (ModMaterial.EMERALD,  () -> Blocks.EMERALD_ORE,  () -> Blocks.DEEPSLATE_EMERALD_ORE,  null,                           UniformInt.of(3, 7),             () -> Items.EMERALD,       1.0F, BlockTags.NEEDS_IRON_TOOL,          BlockTags.EMERALD_ORES,  ItemTags.EMERALD_ORES),
    QUARTZ  (ModMaterial.QUARTZ,   null,                      null,                                () -> Blocks.NETHER_QUARTZ_ORE, UniformInt.of(2, 5),    () -> Items.QUARTZ,        0.2F, null,         null,          null);

    private final ModMaterial material;
    private final Supplier<Block> stone, deepslate, nether;
    @Nullable private final IntProvider xp;
    private final Supplier<Item> result;
    private final float smeltXp;
    @Nullable private final TagKey<Block> toolTier;
    @Nullable private final TagKey<Block> vanillaBlockTag;
    @Nullable private final TagKey<Item> vanillaItemTag;

    VanillaOres(ModMaterial material, Supplier<Block> stone, Supplier<Block> deepslate, Supplier<Block> nether,
                @Nullable IntProvider xp, Supplier<Item> result, float smeltXp, @Nullable TagKey<Block> toolTier,
                @Nullable TagKey<Block> vanillaBlockTag, @Nullable TagKey<Item> vanillaItemTag) {
        this.material = material;
        this.stone = stone;
        this.deepslate = deepslate;
        this.nether = nether;
        this.xp = xp;
        this.result = result;
        this.smeltXp = smeltXp;
        this.toolTier = toolTier;
        this.vanillaBlockTag = vanillaBlockTag;
        this.vanillaItemTag = vanillaItemTag;
    }

    /** Ванильная замена для материала, если есть. */
    public static Optional<VanillaOres> of(ModMaterial material) {
        return Arrays.stream(values()).filter(v -> v.material == material).findFirst();
    }

    /** Заменяет ли эта пара (материал, тип камня) ванильную руду. Например IRON+STONE — да, IRON+END — нет. */
    public static boolean replaces(ModMaterial material, OreType type) {
        return of(material).map(v -> v.vanillaBlock(type) != null).orElse(false);
    }

    @Nullable
    public Block vanillaBlock(OreType type) {
        Supplier<Block> s = switch (type) {
            case STONE -> stone;
            case DEEPSLATE -> deepslate;
            case NETHER -> nether;
            case END -> null;
        };
        return s == null ? null : s.get();
    }

    /** Блок мода с теми же свойствами и поведением, что у ванильной руды. */
    public Block createBlock(OreType type) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.copy(vanillaBlock(type));
        if (this == REDSTONE) return new RedStoneOreBlock(props);              // светится при касании
        if (this == GOLD && type == OreType.NETHER) return new DropExperienceBlock(props, UniformInt.of(0, 1));
        return xp == null ? new Block(props) : new DropExperienceBlock(props, xp);
    }

    public ModMaterial material()                 { return material; }
    /** Во что плавится руда (слиток или сам ресурс). */
    public Item smeltResult()                     { return result.get(); }
    public float smeltXp()                        { return smeltXp; }
    /** null = хватит любой кирки (уголь, кварц, незерское золото). */
    @Nullable public TagKey<Block> toolTier()     { return toolTier; }
    @Nullable public TagKey<Block> vanillaBlockTag() { return vanillaBlockTag; }
    @Nullable public TagKey<Item> vanillaItemTag()   { return vanillaItemTag; }
}
