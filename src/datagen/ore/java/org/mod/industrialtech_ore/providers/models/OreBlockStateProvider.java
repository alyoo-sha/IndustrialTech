package org.mod.industrialtech_ore.providers.models;

import com.mojang.logging.LogUtils;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.slf4j.Logger;

/**
 * Модели и blockstates для руд и блоков материалов (+ модели их BlockItem).
 *
 * <p>Текстуры (textures/block/...):
 * <pre>
 *   tin_ore            -> ores/tin_ore.png
 *   deepslate_tin_ore  -> deepslate_ores/deepslate_tin_ore.png  (+ deepslate_top_tin_ore.png для верха, необязательно)
 *   nether_tin_ore     -> nether_ores/nether_tin_ore.png
 *   end_tin_ore        -> end_ores/end_tin_ore.png
 *   tin_block          -> storage_blocks/tin_block.png
 *   raw_tin_block      -> raw_blocks/raw_tin_block.png
 * </pre>
 * Также ищет прямо в textures/block/&lt;name&gt;.png. Нет картинки -> ванильная заглушка + WARN в логе.
 */
public class OreBlockStateProvider extends BlockStateProvider {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final ExistingFileHelper fileHelper;

    public OreBlockStateProvider(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, Industrialtech_ore.MOD_ID, fileHelper);
        this.fileHelper = fileHelper;
    }

    @Override
    protected void registerStatesAndModels() {
        for (OreType type : OreType.values()) {
            ModOres.of(type).values().forEach(this::oreBlock);
        }

        for (MaterialForm form : MaterialForm.values()) {
            if (form.kind() != MaterialForm.Kind.BLOCK) continue;
            MaterialBlocks.of(form).values().forEach(block -> {
                String name = block.getId().getPath();
                ResourceLocation tex = findTexture(form.textureFolder(), name);
                if (tex == null) tex = missing(name, mcLoc(form.fallbackTexture()));
                simpleBlockWithItem(block.get(), models().cubeAll(name, tex));
            });
        }
    }

    /** Модель руды пишет OreModelProvider — здесь blockstate и модель предмета, ссылающиеся на неё. */
    private void oreBlock(RegistryObject<Block> block) {
        ModelFile model = new ModelFile.UncheckedModelFile(modLoc("block/" + block.getId().getPath()));
        simpleBlockWithItem(block.get(), model);
    }

    /** block/<folder>/<file>.png, затем block/<file>.png, иначе null. */
    private ResourceLocation findTexture(String folder, String file) {
        ResourceLocation inFolder = modLoc("block/" + folder + "/" + file);
        if (exists(inFolder)) return inFolder;
        ResourceLocation flat = modLoc("block/" + file);
        return exists(flat) ? flat : null;
    }

    private boolean exists(ResourceLocation texture) {
        return fileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    private ResourceLocation missing(String name, ResourceLocation fallback) {
        LOGGER.warn("[ores datagen] Нет текстуры для блока {}, ставлю {}", name, fallback);
        return fallback;
    }
}
