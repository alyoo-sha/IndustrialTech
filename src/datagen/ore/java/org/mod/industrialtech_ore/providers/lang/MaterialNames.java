package org.mod.industrialtech_ore.providers.lang;

import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;

/**
 * Как назвать руду / предмет / блок материала на конкретном языке.
 * Реализации: {@link EnglishMaterialNames}, {@link RussianMaterialNames}.
 */
public interface MaterialNames {

    /** tin + NETHER -> "Nether Tin Ore" / "Незерская оловянная руда" */
    String ore(OreType type, ModMaterial material);

    /** tin + INGOT -> "Tin Ingot" / "Слиток олова" (для предметов и блоков материалов) */
    String form(MaterialForm form, ModMaterial material);
}
