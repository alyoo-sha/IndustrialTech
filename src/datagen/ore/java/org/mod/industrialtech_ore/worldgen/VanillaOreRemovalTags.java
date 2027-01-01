package org.mod.industrialtech_ore.worldgen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import org.mod.industrialtech_ore.Industrialtech_ore;

import java.util.concurrent.CompletableFuture;

/**
 * Пишет data/yourmod/tags/worldgen/placed_feature/removed_vanilla_ores.json —
 * список ванильных жил, которые убирает biome modifier.
 * Записи optional: если какой-то жилы нет в версии игры, мир всё равно загрузится.
 */
public class VanillaOreRemovalTags extends TagsProvider<PlacedFeature> {

    public VanillaOreRemovalTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                 @Nullable ExistingFileHelper fileHelper) {
        super(output, Registries.PLACED_FEATURE, lookup, Industrialtech_ore.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagAppender<PlacedFeature> tag = tag(VanillaOreGen.REMOVED_VANILLA);
        VanillaOreGen.removedVanillaIds().forEach(tag::addOptional);
    }
}
