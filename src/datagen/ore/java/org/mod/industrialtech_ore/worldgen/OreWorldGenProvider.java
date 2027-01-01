package org.mod.industrialtech_ore.worldgen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.registries.ForgeRegistries;
import org.mod.industrialtech_ore.Industrialtech_ore;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Пишет JSON генерации руд: data/yourmod/worldgen/... и data/yourmod/forge/biome_modifier/...
 *
 * Если в моде УЖЕ есть свой DatapackBuiltinEntriesProvider — этот не подключай,
 * а вызови OreWorldGen.configured/placed/biomeModifiers из своих bootstrap-методов.
 */
public class OreWorldGenProvider extends DatapackBuiltinEntriesProvider {

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, OreWorldGen::configured)
            .add(Registries.PLACED_FEATURE, OreWorldGen::placed)
            .add(ForgeRegistries.Keys.BIOME_MODIFIERS, OreWorldGen::biomeModifiers);

    public OreWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(Industrialtech_ore.MOD_ID));
    }
}
