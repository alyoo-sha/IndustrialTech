package org.mod.industrialtech_ore.providers.loot;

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

    /** Что падает с руды: наш raw_X, иначе minecraft:raw_X, иначе minecraft:X (diamond, emerald, coal), иначе null. */
    static Item oreDrop(ModMaterial m) {
        RegistryObject<Item> own = MaterialItems.get(MaterialForm.RAW_ITEM, m);
        if (own != null) return own.get();
        Item vanilla = vanilla("raw_" + m.getName());
        return vanilla != null ? vanilla : vanilla(m.getName());
    }

    private static Item vanilla(String path) {
        ResourceLocation id = Industrialtech_ore.makeId("minecraft", path);
        return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
    }
}
