package org.mod.industrialtech_ae.core.init;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.mod.industrialtech_ae.Industrialtech_ae;
import org.mod.industrialtech_ae.common.network.FilterInteractPacket;
import org.mod.industrialtech_ae.common.network.FluidInteractPacket;
import org.mod.industrialtech_ae.common.network.FluidSyncPacket;
import org.mod.industrialtech_ae.common.network.ItemFilterInteractPacket;
import org.mod.industrialtech_ae.common.network.ItemInteractPacket;
import org.mod.industrialtech_ae.common.network.ItemSyncPacket;
import org.mod.nova_core.nlib.network.BaseNetworkHandler;

/** Сеть ae на BaseNetworkHandler. Публичный API прежний, вызывающий код менять не нужно. */
public class IAeModNetworking {
    private static final BaseNetworkHandler NETWORK = new BaseNetworkHandler(Industrialtech_ae.makeId("messages"));

    private IAeModNetworking() {}

    // Порядок регистрации задаёт id пакетов: он такой же, как был / Registration order sets packet ids: same as before
    public static void init() {
        NETWORK.register(FluidInteractPacket.class, new FluidInteractPacket(), NetworkDirection.PLAY_TO_SERVER);
        NETWORK.register(FluidSyncPacket.class, new FluidSyncPacket(), NetworkDirection.PLAY_TO_CLIENT);
        NETWORK.register(FilterInteractPacket.class, new FilterInteractPacket(), NetworkDirection.PLAY_TO_SERVER);
        NETWORK.register(ItemSyncPacket.class, new ItemSyncPacket(), NetworkDirection.PLAY_TO_CLIENT);
        NETWORK.register(ItemFilterInteractPacket.class, new ItemFilterInteractPacket(), NetworkDirection.PLAY_TO_SERVER);
        NETWORK.register(ItemInteractPacket.class, new ItemInteractPacket(), NetworkDirection.PLAY_TO_SERVER);
    }

    public static <MSG> void sendToServer(MSG message) {
        NETWORK.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        NETWORK.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static SimpleChannel getChannel() {
        return NETWORK.getChannel();
    }
}