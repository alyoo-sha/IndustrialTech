package org.mod.industrialtech_ore.common.block;

import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.core.material.ModMaterial;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import org.mod.nova_core.nlib.block.BaseBlock;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Регистрация всех руд: для каждого типа камня × каждого материала, у которого есть такая руда.
 * ModOres.get(OreType.NETHER, ModMaterial.SILVER) -> nether_silver_ore
 */
public final class ModOres {

    private static final Map<OreType, Map<ModMaterial, RegistryObject<Block>>> ORES = new EnumMap<>(OreType.class);

    static {
        for (OreType type : OreType.values()) {
            ORES.put(type, new LinkedHashMap<>());
        }
    }

    private static boolean generated = false;

    private ModOres() {
    }

    public static void generate() {
        if (generated) return;
        generated = true;

        for (OreType type : OreType.values()) {
            for (ModMaterial material : ModMaterial.values()) {
                if (!type.isEnabledFor(material)) continue;
                // Замена ванильной руды — копия ванильного блока (опыт, свечение редстоуна и т.д.),
                // иначе обычный блок руды с настройками из OreType.
                Supplier<Block> factory = VanillaOres.of(material)
                        .filter(v -> v.vanillaBlock(type) != null)
                        .<Supplier<Block>>map(v -> () -> v.createBlock(type))
                        .orElse(() -> new BaseBlock(p -> type.createProperties()));

                ORES.get(type).put(material, OreSetup.registerBlockWithItem(type.blockName(material), factory));
            }
        }
    }

    /** Все руды одного типа камня: материал -> блок. */
    public static Map<ModMaterial, RegistryObject<Block>> of(OreType type) {
        return Collections.unmodifiableMap(ORES.get(type));
    }

    /** Конкретная руда или null. */
    public static RegistryObject<Block> get(OreType type, ModMaterial material) {
        return ORES.get(type).get(material);
    }

    /** Все руды подряд (для креатива и т.п.). */
    public static Stream<RegistryObject<Block>> all() {
        return ORES.values().stream().flatMap(m -> m.values().stream());
    }
}
