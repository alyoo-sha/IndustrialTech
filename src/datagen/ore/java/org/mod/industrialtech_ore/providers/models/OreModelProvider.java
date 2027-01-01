package org.mod.industrialtech_ore.providers.models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.mod.industrialtech.Industrialtech;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.core.OreSetup;
import org.mod.industrialtech_ore.providers.models.OreTextures;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Модели всех руд (models/block/<id>.json): 1 или 2 куба одного размера.
 *   слой 1: камень (или нарисованная руда)
 *   слой 2: пятна руды, render_type cutout
 * FUSION_EMISSIVE = true  -> "loader": "fusion:model", у пятен "emissive": true (светятся).
 * FUSION_EMISSIVE = false -> обычная ванильная модель, Fusion не нужен.
 */
public class OreModelProvider implements DataProvider {

    private static final Logger LOGGER = LogUtils.getLogger();

    private final PackOutput.PathProvider models;
    private final OreTextures textures;

    public OreModelProvider(PackOutput output, ExistingFileHelper files) {
        this.models = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models/block");
        this.textures = new OreTextures(files);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        for (OreType type : OreType.values()) {
            ModOres.of(type).forEach((material, block) -> {
                String id = block.getId().getPath();
                OreTextures.Ore tex = textures.ore(type, material);
                if (tex.problem() != null) {
                    LOGGER.warn("[ores datagen] {}: {}", id, tex.problem());
                }
                futures.add(DataProvider.saveStable(cache, model(tex),
                        models.json(Industrialtech_ore.makeId(id))));
            });
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static JsonObject model(OreTextures.Ore tex) {
        boolean overlay = tex.overlay() != null;
        boolean glow = overlay && OreSetup.FUSION_EMISSIVE;

        JsonObject json = new JsonObject();
        if (glow) {
            json.addProperty("loader", "fusion:model");
            json.addProperty("type", "base");
        }
        json.addProperty("parent", "minecraft:block/block");
        if (overlay) {
            json.addProperty("render_type", "minecraft:cutout");
        }

        JsonObject t = new JsonObject();
        t.addProperty("particle", tex.stone().toString());
        t.addProperty("side", tex.stone().toString());
        t.addProperty("end", tex.stoneTop().toString());
        if (overlay) t.addProperty("overlay", tex.overlay().toString());
        json.add("textures", t);

        JsonArray elements = new JsonArray();
        elements.add(cube("#side", "#end", false));
        if (overlay) elements.add(cube("#overlay", "#overlay", glow));
        json.add("elements", elements);
        return json;
    }

    /** Полный куб 16x16x16; верх/низ — endTex, бока — sideTex. */
    private static JsonObject cube(String sideTex, String endTex, boolean emissive) {
        JsonObject el = new JsonObject();
        el.add("from", vec(0, 0, 0));
        el.add("to", vec(16, 16, 16));
        if (emissive) {
            el.addProperty("emissive", true);           // Fusion: полная яркость
            el.addProperty("ambient_occlusion", false); // без затемнения по углам
        }
        JsonObject faces = new JsonObject();
        for (Direction d : Direction.values()) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", d.getAxis() == Direction.Axis.Y ? endTex : sideTex);
            face.addProperty("cullface", d.getName());
            faces.add(d.getName(), face);
        }
        el.add("faces", faces);
        return el;
    }

    private static JsonArray vec(int x, int y, int z) {
        JsonArray a = new JsonArray();
        a.add(x);
        a.add(y);
        a.add(z);
        return a;
    }

    @Override
    public String getName() {
        return "Ore models: " + Industrialtech_ore.MOD_ID;
    }
}