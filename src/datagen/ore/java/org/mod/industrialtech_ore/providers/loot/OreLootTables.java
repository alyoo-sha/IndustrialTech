package org.mod.industrialtech_ore.providers.loot;

import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.registries.RegistryObject;

import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Лут:
 *  руда  -> сырьё (1 шт. + удача, как железная руда), с шёлковым касанием — сама руда;
 *           если сырья нет — руда падает сама;
 *  блоки хранения и raw-блоки -> сами себя.
 */
public class OreLootTables extends BlockLootSubProvider {

    public OreLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    public static LootTableProvider create(PackOutput output) {
        return new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(OreLootTables::new, LootContextParamSets.BLOCK)));
    }

    @Override
    protected void generate() {
        for (OreType type : OreType.values()) {
            ModOres.of(type).forEach((material, block) -> {
                if (VanillaOres.replaces(material, type)) {
                    add(block.get(), vanillaLoot(VanillaOres.of(material).get(), type, block.get()));
                    return;
                }
                Item drop = VanillaFallback.oreDrop(material);
                if (drop != null) {
                    // createOreDrop = 1 шт. + бонус удачи + шёлковое касание
                    // Хочешь 2-5 шт. как у меди — см. BlockLootSubProvider#createCopperOreDrops
                    add(block.get(), b -> createOreDrop(b, drop));
                } else {
                    dropSelf(block.get());
                }
            });
        }
        MaterialBlocks.all().forEach(block -> dropSelf(block.get()));
    }

    /** Лут точно как у ванильной руды. */
    private LootTable.Builder vanillaLoot(VanillaOres ore, OreType type, Block block) {
        return switch (ore) {
            case COAL -> createOreDrop(block, Items.COAL);
            case IRON -> createOreDrop(block, Items.RAW_IRON);
            case COPPER -> createCopperOreDrops(block);
            case GOLD -> type == OreType.NETHER
                    // незерское золото: 2-6 самородков + удача
                    ? createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                    LootItem.lootTableItem(Items.GOLD_NUGGET)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F)))
                            .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))))
                    : createOreDrop(block, Items.RAW_GOLD);
            case REDSTONE -> createRedstoneOreDrops(block);
            case LAPIS -> createLapisOreDrops(block);
            case DIAMOND -> createOreDrop(block, Items.DIAMOND);
            case EMERALD -> createOreDrop(block, Items.EMERALD);
            case QUARTZ -> createOreDrop(block, Items.QUARTZ);
        };
    }

    /** Только наши блоки — иначе провайдер потребует лут для всех блоков мода. */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Stream.concat(ModOres.all(), MaterialBlocks.all()).map(RegistryObject::get)::iterator;
    }
}
