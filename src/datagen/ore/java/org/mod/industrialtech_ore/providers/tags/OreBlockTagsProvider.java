package org.mod.industrialtech_ore.providers.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.concurrent.CompletableFuture;

/**
 * Теги блоков:
 *  yourmod:ores / deepslate_ores / nether_ores / end_ores
 *  forge:ores (+ forge:ores/tin) , forge:storage_blocks (+ forge:storage_blocks/tin)
 *  minecraft:mineable/pickaxe, needs_iron_tool / needs_stone_tool
 */
public class OreBlockTagsProvider extends BlockTagsProvider {

    public OreBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                @Nullable ExistingFileHelper fileHelper) {
        super(output, lookup, Industrialtech_ore.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (OreType type : OreType.values()) {
            ModOres.of(type).forEach((material, block) -> {
                tag(type.tag()).add(block.get());
                tag(forge("ores/" + material.getName())).add(block.get());
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.get());

                VanillaOres vanilla = VanillaOres.replaces(material, type) ? VanillaOres.of(material).get() : null;
                if (vanilla == null) {
                    tag(BlockTags.NEEDS_IRON_TOOL).add(block.get());
                } else {
                    // как у ванильной руды: нужная кирка + minecraft:iron_ores и т.п.
                    if (vanilla.toolTier() != null) tag(vanilla.toolTier()).add(block.get());
                    if (vanilla.vanillaBlockTag() != null) tag(vanilla.vanillaBlockTag()).add(block.get());
                }
            });
            tag(Tags.Blocks.ORES).addTag(type.tag());
        }

        MaterialBlocks.of(MaterialForm.STORAGE_BLOCK).forEach((material, block) -> {
            tag(Tags.Blocks.STORAGE_BLOCKS).add(block.get());
            tag(forge("storage_blocks/" + material.getName())).add(block.get());
        });
        MaterialBlocks.of(MaterialForm.RAW_BLOCK).forEach((material, block) -> {
            tag(Tags.Blocks.STORAGE_BLOCKS).add(block.get());
            tag(forge("storage_blocks/raw_" + material.getName())).add(block.get());
        });
        MaterialBlocks.all().forEach(block -> {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.get());
            tag(BlockTags.NEEDS_STONE_TOOL).add(block.get());
        });
    }

    static TagKey<Block> forge(String path) {
        return BlockTags.create(Industrialtech_ore.makeId("forge", path));
    }
}
