package org.mod.industrialtech_ore.providers.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.common.item.MaterialItems;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.concurrent.CompletableFuture;

/**
 * Теги предметов в формате Forge — чтобы другие моды (печи, дробилки) понимали твои материалы:
 *  forge:ingots/tin, forge:nuggets/tin, forge:raw_materials/tin, forge:dusts/tin, forge:plates/tin, forge:rods/tin
 *  + копии блочных тегов (forge:ores/tin, forge:storage_blocks/tin ...)
 */
public class OreItemTagsProvider extends ItemTagsProvider {

    public OreItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                               @Nullable ExistingFileHelper fileHelper) {
        super(output, lookup, blockTags, Industrialtech_ore.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MaterialForm form : MaterialForm.values()) {
            if (form.kind() != MaterialForm.Kind.ITEM) continue;
            String group = forgeGroup(form);
            MaterialItems.of(form).forEach((material, item) -> {
                tag(forge(group)).add(item.get());
                tag(forge(group + "/" + material.getName())).add(item.get());
            });
        }

        // Блоки: копируем те же теги в предметы
        for (OreType type : OreType.values()) {
            ModOres.of(type).keySet().forEach(m -> copy(
                    OreBlockTagsProvider.forge("ores/" + m.getName()), forge("ores/" + m.getName())));
        }
        // minecraft:iron_ores и т.п. для заменённых ванильных руд
        for (VanillaOres v : VanillaOres.values()) {
            if (v.vanillaBlockTag() != null) copy(v.vanillaBlockTag(), v.vanillaItemTag());
        }
        MaterialBlocks.of(MaterialForm.STORAGE_BLOCK).keySet().forEach(m -> copy(
                OreBlockTagsProvider.forge("storage_blocks/" + m.getName()), forge("storage_blocks/" + m.getName())));
        MaterialBlocks.of(MaterialForm.RAW_BLOCK).keySet().forEach(m -> copy(
                OreBlockTagsProvider.forge("storage_blocks/raw_" + m.getName()), forge("storage_blocks/raw_" + m.getName())));
    }

    private static String forgeGroup(MaterialForm form) {
        return switch (form) {
            case INGOT -> "ingots";
            case NUGGET -> "nuggets";
            case RAW_ITEM -> "raw_materials";
            case DUST -> "dusts";
            case PLATE -> "plates";
            case ROD -> "rods";
            default -> throw new IllegalArgumentException(form.name());
        };
    }

    private static TagKey<Item> forge(String path) {
        return ItemTags.create(Industrialtech_ore.makeId("forge", path));
    }
}
