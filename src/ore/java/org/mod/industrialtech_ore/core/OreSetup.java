package org.mod.industrialtech_ore.core;

import org.mod.nova_core.nlib.item.BaseBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.mod.industrialtech_ore.Industrialtech_ore;
import org.mod.industrialtech_ore.common.block.MaterialBlocks;
import org.mod.industrialtech_ore.common.block.ModOres;
import org.mod.industrialtech_ore.common.item.MaterialItems;

import java.util.function.Supplier;

import static org.mod.industrialtech_ore.Industrialtech_ore.MOD_ID;

/**
 * Точка входа всей системы руд и материалов.
 *
 * <p>Подключение в главном классе мода (в конструкторе):
 * <pre>
 *   IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
 *   OreSetup.register(bus);
 * </pre>
 */
public final class OreSetup {

    /**
     * Светящиеся руды через мод Fusion (модели с emissive-оверлеем, см. datagen/FusionOreModelProvider).
     * true  -> нужен установленный Fusion на клиенте.
     * false -> обычные модели, Fusion не нужен. После изменения — ./gradlew runData.
     */
    public static final boolean FUSION_EMISSIVE = true;

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    /** Вкладка креатива со всеми рудами, блоками и предметами материалов. */
    public static final RegistryObject<CreativeModeTab> ORES_TAB = TABS.register("ores",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MOD_ID + ".ores"))
                    .icon(() -> new ItemStack(Items.RAW_IRON))
                    .displayItems((params, output) -> {
                        ModOres.all().forEach(b -> output.accept(b.get()));
                        MaterialBlocks.all().forEach(b -> output.accept(b.get()));
                        MaterialItems.all().forEach(i -> output.accept(i.get()));
                    })
                    .build());

    private OreSetup() {
    }

    /** Создаёт все блоки/предметы и вешает регистры на шину мода. Вызывать один раз. */
    public static void register() {
        ModOres.generate();
        MaterialBlocks.generate();
        MaterialItems.generate();

        BLOCKS.register(Industrialtech_ore.modEventBus);
        ITEMS.register(Industrialtech_ore.modEventBus);
        TABS.register(Industrialtech_ore.modEventBus);
    }

    /** Регистрирует блок и сразу его BlockItem под тем же именем. */
    public static RegistryObject<Block> registerBlockWithItem(String name, Supplier<Block> block) {
        RegistryObject<Block> registered = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BaseBlockItem(registered.get()));
        return registered;
    }
}
