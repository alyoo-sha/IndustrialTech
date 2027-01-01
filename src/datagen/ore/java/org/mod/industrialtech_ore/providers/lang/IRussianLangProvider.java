package org.mod.industrialtech_ore.providers.lang;

import net.minecraft.data.PackOutput;
import org.mod.industrialtech_ore.Industrialtech_ore;

public class IRussianLangProvider extends ILangProvider {
    public IRussianLangProvider(PackOutput output) {
        super(output, Industrialtech_ore.MOD_ID, "ru_ru");
    }

    @Override
    protected void addTranslations() {
        addGui("ores", "Руды и материалы");

        // все руды, слитки, пыль, пластины, блоки...
        addOresAndMaterials(new RussianMaterialNames());
    }
}
