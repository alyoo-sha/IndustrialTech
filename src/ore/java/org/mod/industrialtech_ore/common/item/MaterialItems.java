package org.mod.industrialtech_ore.common.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;
import org.mod.nova_core.nlib.item.BaseItem;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Предметы материалов: слитки, самородки, сырьё, пыль, пластины, стержни.
 * Берутся все формы с kind == ITEM из MaterialForm.
 * MaterialItems.get(MaterialForm.INGOT, ModMaterial.TIN) -> tin_ingot
 */
public final class MaterialItems {

    private static final Map<MaterialForm, Map<ModMaterial, RegistryObject<Item>>> ITEMS = new EnumMap<>(MaterialForm.class);
    private static boolean generated = false;

    private MaterialItems() {
    }

    public static void generate() {
        if (generated) return;
        generated = true;

        for (MaterialForm form : MaterialForm.values()) {
            if (form.kind() != MaterialForm.Kind.ITEM) continue;
            Map<ModMaterial, RegistryObject<Item>> map = new LinkedHashMap<>();
            ITEMS.put(form, map);

            for (ModMaterial material : ModMaterial.values()) {
                if (!material.has(form)) continue;
                map.put(material, OreSetup.ITEMS.register(
                        form.id(material),
                        BaseItem::new));
            }
        }
    }

    public static Map<ModMaterial, RegistryObject<Item>> of(MaterialForm form) {
        return Collections.unmodifiableMap(ITEMS.getOrDefault(form, Map.of()));
    }

    public static RegistryObject<Item> get(MaterialForm form, ModMaterial material) {
        return of(form).get(material);
    }

    public static Stream<RegistryObject<Item>> all() {
        return ITEMS.values().stream().flatMap(m -> m.values().stream());
    }
}
