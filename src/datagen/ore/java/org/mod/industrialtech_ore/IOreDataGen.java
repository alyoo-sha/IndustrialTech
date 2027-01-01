package org.mod.industrialtech_ore;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


import org.mod.industrialtech_ore.providers.lang.IEnglishLangProvider;
import org.mod.industrialtech_ore.providers.lang.IRussianLangProvider;
import org.mod.industrialtech_ore.providers.loot.OreLootTables;
import org.mod.industrialtech_ore.providers.models.OreBlockStateProvider;
import org.mod.industrialtech_ore.providers.models.OreItemModelProvider;
import org.mod.industrialtech_ore.providers.models.OreModelProvider;
import org.mod.industrialtech_ore.providers.recipe.OreRecipeProvider;
import org.mod.industrialtech_ore.providers.tags.OreBlockTagsProvider;
import org.mod.industrialtech_ore.providers.tags.OreItemTagsProvider;
import org.mod.industrialtech_ore.worldgen.OreWorldGenProvider;
import org.mod.industrialtech_ore.worldgen.VanillaOreRemovalTags;

import java.util.concurrent.CompletableFuture;

/**
 * Подключает все генераторы данных. Запуск: ./gradlew runData
 *
 * ВАЖНО: Minecraft не разрешает два провайдера одного вида в одном моде
 * (ошибка "Duplicate provider"). Если в моде уже есть свои BlockStateProvider,
 * RecipeProvider, LootTableProvider, теги, язык или worldgen — убери соответствующую строку здесь
 * и перенеси вызовы в свой провайдер.
 */

@Mod.EventBusSubscriber(modid = Industrialtech_ore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class IOreDataGen {
    private IOreDataGen() {}

    /**
     * Обработчик события для генерации данных (Json файлов для ресурса мода).
     *
     * @param event события GatherDataEvent, содержащие параметры генерации.
     */
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput packOutput = gen.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        //DataGen client
        if (event.includeClient()) {
            addClientProviders(gen, packOutput, existingFileHelper);
        }

        // DataGen server
        if (event.includeServer()) {
            addServerProviders(gen, packOutput, lookupProvider, existingFileHelper);
        }
    }

    private static void addClientProviders(DataGenerator generator, PackOutput packOutput,
                                           ExistingFileHelper existingFileHelper) {
        //Block & Item Providers
        generator.addProvider(true, new OreBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(true, new OreItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(true, new OreModelProvider(packOutput, existingFileHelper)); // светящиеся руды

        //Languages Providers
        generator.addProvider(true, new IEnglishLangProvider(packOutput));
        generator.addProvider(true, new IRussianLangProvider(packOutput));
    }

    private static void addServerProviders(DataGenerator generator, PackOutput packOutput,
                                           CompletableFuture<HolderLookup.Provider> lookupProvider,
                                           ExistingFileHelper existingFileHelper) {
        //Recipe & LootTable Providers
        generator.addProvider(true, OreLootTables.create(packOutput));
        generator.addProvider(true, new OreRecipeProvider(packOutput));

        //Tag Providers
        generator.addProvider(true, new VanillaOreRemovalTags(packOutput, lookupProvider, existingFileHelper));
        OreBlockTagsProvider blockTags = generator.addProvider(true, new OreBlockTagsProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(true, new OreItemTagsProvider(packOutput, lookupProvider, blockTags.contentsGetter(), existingFileHelper));

        //GlobalLootModifications Providers
        generator.addProvider(true, new OreWorldGenProvider(packOutput, lookupProvider));

        //
    }
}
