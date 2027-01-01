package org.mod.industrialtech_ore;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.mod.industrialtech_ore.core.OreSetup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Industrialtech_ore.MOD_ID)
public class Industrialtech_ore {
    public static final String MOD_ID = "industrialtech_ore";
    public static final String MOD_NAME = "IndustrialTech: Ore";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    public static IEventBus modEventBus;

    public Industrialtech_ore(FMLJavaModLoadingContext context) {
        modEventBus = context.getModEventBus();
        OreSetup.register();

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }



    public static ResourceLocation parse(String path) {
        return ResourceLocation.parse(path);
    }

    @Contract("_ -> new")
    public static @NotNull ResourceLocation makeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ResourceLocation makeId(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
        }
    }
}
