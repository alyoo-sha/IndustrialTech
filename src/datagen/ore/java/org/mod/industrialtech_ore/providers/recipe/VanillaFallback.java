package org.mod.industrialtech_ore.providers.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.item.MaterialItems;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;

/**
 * Для ванильных материалов (IRON, GOLD...) своих raw/слитков нет —
 * тогда берём ванильные: minecraft:raw_iron, minecraft:iron_ingot.
 */
final class VanillaFallback {

    private VanillaFallback() {
    }
    /** Во что переплавляется: наш X_ingot, иначе minecraft:X_ingot, иначе null. */
    static Item ingot(ModMaterial m) {
        RegistryObject<Item> own = MaterialItems.get(MaterialForm.INGOT, m);
        return own != null ? own.get() : vanilla(m.getName() + "_ingot");
    }

    private static Item vanilla(String path) {
        ResourceLocation id = Industrialtech_ore.makeId("minecraft", path);
        return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
    }
}
