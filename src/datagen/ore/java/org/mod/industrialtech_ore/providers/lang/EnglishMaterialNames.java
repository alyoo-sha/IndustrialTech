package org.mod.industrialtech_ore.providers.lang;

import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;

import java.util.Map;

/**
 * Английские названия в стиле ванили: "Tin Ore", "Deepslate Tin Ore", "Raw Tin", "Block of Tin".
 */
public class EnglishMaterialNames implements MaterialNames {

    /** Если имя материала в коде не совпадает с нормальным английским. */
    private static final Map<String, String> DISPLAY = Map.of(
            "platium", "Platinum",
            "wolfram", "Tungsten",
            "lapis", "Lapis Lazuli",
            "quartz", "Quartz"
    );

    private static String name(ModMaterial m) {
        String id = m.getName();
        return DISPLAY.getOrDefault(id, Character.toUpperCase(id.charAt(0)) + id.substring(1));
    }

    @Override
    public String ore(OreType type, ModMaterial m) {
        return switch (type) {
            case STONE -> name(m) + " Ore";
            case DEEPSLATE -> "Deepslate " + name(m) + " Ore";
            case NETHER -> "Nether " + name(m) + " Ore";
            case END -> "End " + name(m) + " Ore";
        };
    }

    @Override
    public String form(MaterialForm form, ModMaterial m) {
        return switch (form) {
            case INGOT -> name(m) + " Ingot";
            case NUGGET -> name(m) + " Nugget";
            case RAW_ITEM -> "Raw " + name(m);
            case DUST -> name(m) + " Dust";
            case PLATE -> name(m) + " Plate";
            case ROD -> name(m) + " Rod";
            case STORAGE_BLOCK -> "Block of " + name(m);
            case RAW_BLOCK -> "Block of Raw " + name(m);
            default -> throw new IllegalArgumentException("Руды называются через ore(): " + form);
        };
    }
}
