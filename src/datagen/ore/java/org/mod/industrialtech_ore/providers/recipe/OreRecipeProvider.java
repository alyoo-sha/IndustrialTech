package org.mod.industrialtech_ore.providers.recipe;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.block.OreType;
import org.mod.industrialtech_ore.common.item.MaterialItems;
import org.mod.industrialtech_ore.core.material.MaterialForm;
import org.mod.industrialtech_ore.core.material.ModMaterial;
import org.mod.industrialtech_ore.core.vanilla.VanillaOres;

import java.util.function.Consumer;

/**
 * Рецепты:
 *  руда / сырьё -> слиток   (печь 200 тиков, плавильня 100)
 *  9 слитков  <-> блок
 *  9 самородков <-> слиток
 *  9 сырья    <-> raw-блок
 */
public class OreRecipeProvider extends RecipeProvider {

    public OreRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> out) {
        for (ModMaterial m : ModMaterial.values()) {
            Item ingot = VanillaFallback.ingot(m);
            String name = m.getName();

            // ----- переплавка заменённых ванильных руд: как в ванилле -----
            VanillaOres vanilla = VanillaOres.of(m).orElse(null);
            if (vanilla != null) {
                for (OreType type : OreType.values()) {
                    RegistryObject<Block> ore = ModOres.get(type, m);
                    if (ore != null && VanillaOres.replaces(m, type)) {
                        Item result = (vanilla == VanillaOres.GOLD && type == OreType.NETHER) ? Items.GOLD_INGOT : vanilla.smeltResult();
                        cook(out, ore.get(), result, vanilla.smeltXp(), ore.getId().getPath());
                    }
                }
            }

            // ----- переплавка своих руд и сырья -----
            if (ingot != null) {
                for (OreType type : OreType.values()) {
                    RegistryObject<Block> ore = ModOres.get(type, m);
                    if (ore != null && !VanillaOres.replaces(m, type)) cook(out, ore.get(), ingot, 1.0F, ore.getId().getPath());
                }
                RegistryObject<Item> raw = MaterialItems.get(MaterialForm.RAW_ITEM, m);
                if (raw != null) cook(out, raw.get(), ingot, 0.7F, raw.getId().getPath());
            }

            // ----- упаковка 3x3 -----
            nine(out, MaterialItems.get(MaterialForm.INGOT, m), MaterialBlocks.get(MaterialForm.STORAGE_BLOCK, m), name + "_block");
            nine(out, MaterialItems.get(MaterialForm.NUGGET, m), MaterialItems.get(MaterialForm.INGOT, m), name + "_ingot_from_nuggets");
            nine(out, MaterialItems.get(MaterialForm.RAW_ITEM, m), MaterialBlocks.get(MaterialForm.RAW_BLOCK, m), "raw_" + name + "_block");
        }
    }

    /** Печь + плавильная печь. */
    private void cook(Consumer<FinishedRecipe> out, ItemLike input, Item result, float xp, String from) {
        String id = itemPath(result) + "_from_" + from;
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 200)
                .unlockedBy("has_" + from, has(input))
                .save(out, rl(id + "_smelting"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 100)
                .unlockedBy("has_" + from, has(input))
                .save(out, rl(id + "_blasting"));
    }

    /** 9 small -> 1 big и обратно. Если чего-то из пары нет — пропускаем. */
    private void nine(Consumer<FinishedRecipe> out, RegistryObject<? extends ItemLike> small,
                      RegistryObject<? extends ItemLike> big, String id) {
        if (small == null || big == null) return;
        ItemLike s = small.get();
        ItemLike b = big.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, b)
                .define('#', s)
                .pattern("###").pattern("###").pattern("###")
                .unlockedBy("has_item", has(s))
                .save(out, rl(id));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, s, 9)
                .requires(b)
                .unlockedBy("has_item", has(b))
                .save(out, rl(itemPath(s) + "_from_" + itemPath(b)));
    }

    private static String itemPath(ItemLike item) {
        return ForgeRegistries.ITEMS.getKey(item.asItem()).getPath();
    }

    private static ResourceLocation rl(String path) {
        return Industrialtech_ore.makeId(Industrialtech_ore.MOD_ID, path);
    }
}
