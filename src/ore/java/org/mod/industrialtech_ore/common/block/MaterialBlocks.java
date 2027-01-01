package org.mod.industrialtech_ore.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;
import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;
import org.mod.nova_core.nlib.block.BaseBlock;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Блоки материалов: блок хранения (tin_block) и блок сырья (raw_tin_block).
 * Берутся все формы с kind == BLOCK из MaterialForm.
 */
public final class MaterialBlocks {

    private static final Map<MaterialForm, Map<ModMaterial, RegistryObject<Block>>> BLOCKS = new EnumMap<>(MaterialForm.class);
    private static boolean generated = false;

    private MaterialBlocks() {
    }

    public static void generate() {
        if (generated) return;
        generated = true;

        for (MaterialForm form : MaterialForm.values()) {
            if (form.kind() != MaterialForm.Kind.BLOCK) continue;
            Map<ModMaterial, RegistryObject<Block>> map = new LinkedHashMap<>();
            BLOCKS.put(form, map);

            for (ModMaterial material : ModMaterial.values()) {
                if (!material.has(form)) continue;
                Block base = form == MaterialForm.RAW_BLOCK ? Blocks.RAW_IRON_BLOCK : Blocks.IRON_BLOCK;
                map.put(material, OreSetup.registerBlockWithItem(
                        form.id(material),
                        () -> new BaseBlock(p -> BlockBehaviour.Properties.copy(base))));
            }
        }
    }

    /** Например of(MaterialForm.STORAGE_BLOCK) -> все tin_block, silver_block... */
    public static Map<ModMaterial, RegistryObject<Block>> of(MaterialForm form) {
        return Collections.unmodifiableMap(BLOCKS.getOrDefault(form, Map.of()));
    }

    public static RegistryObject<Block> get(MaterialForm form, ModMaterial material) {
        return of(form).get(material);
    }

    public static Stream<RegistryObject<Block>> all() {
        return BLOCKS.values().stream().flatMap(m -> m.values().stream());
    }
}
