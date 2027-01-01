package org.mod.industrialtech_ore.providers.models;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.item.MaterialItems;
import org.mod.industrialtech_ore.core.material.MaterialForm;

/**
 * Модели предметов материалов. Текстуры: textures/item/<папка формы>/<id>.png,
 * например item/ingot/tin_ingot.png, item/raw/raw_tin.png (или просто item/tin_ingot.png).
 * Модели блоков-предметов делает OreBlockStateProvider.
 */
public class OreItemModelProvider extends ItemModelProvider {

    private final ExistingFileHelper fileHelper;

    public OreItemModelProvider(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, Industrialtech_ore.MOD_ID, fileHelper);
        this.fileHelper = fileHelper;
    }

    @Override
    protected void registerModels() {
        for (MaterialForm form : MaterialForm.values()) {
            if (form.kind() != MaterialForm.Kind.ITEM) continue;
            MaterialItems.of(form).values().forEach(item -> {
                String name = item.getId().getPath();
                ResourceLocation tex = modLoc("item/" + form.textureFolder() + "/" + name);
                if (!exists(tex)) tex = modLoc("item/" + name);
                if (!exists(tex)) {
                    tex = mcLoc(form.fallbackTexture());
                    Industrialtech_ore.LOGGER.warn("[ores datagen] Нет текстуры для предмета {}, ставлю {}", name, tex);
                }
                withExistingParent(name, mcLoc("item/generated")).texture("layer0", tex);
            });
        }
    }

    private boolean exists(ResourceLocation texture) {
        return fileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }
}
