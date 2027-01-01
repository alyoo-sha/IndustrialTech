package org.mod.industrialtech_ore.providers.lang;

import net.minecraft.data.PackOutput;
import org.mod.industrialtech_ore.Industrialtech_ore;

public class IEnglishLangProvider extends ILangProvider {
    public IEnglishLangProvider(PackOutput output) {
        super(output, Industrialtech_ore.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addGui("ores", "Ores & Materials");

        // все руды, слитки, пыль, пластины, блоки...
        addOresAndMaterials(new EnglishMaterialNames());


    }
}
