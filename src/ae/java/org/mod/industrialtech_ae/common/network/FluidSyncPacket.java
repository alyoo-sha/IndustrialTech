package org.mod.industrialtech_ae.common.network;

import appeng.api.stacks.AEFluidKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;
import org.mod.industrialtech_ae.common.menu.BulkFluidTankMenu;
import org.mod.nova_core.nlib.network.message.Message;

import java.util.function.Supplier;

public class FluidSyncPacket extends Message<FluidSyncPacket> {
    private final BlockPos pos;
    private final CompoundTag fluidTag;
    private final long amount;
    private final CompoundTag filterTag;
    private final boolean online;

    // Конструктор-прототип (нужен для регистрации); приведения типов обязательны,
    // т.к. есть второй, приватный, конструктор с CompoundTag
    public FluidSyncPacket() {
        this(BlockPos.ZERO, (AEFluidKey) null, 0L, (AEFluidKey) null, false);
    }

    public FluidSyncPacket(BlockPos pos, AEFluidKey fluid, long amount, AEFluidKey filter, boolean online) {
        this.pos = pos;
        this.fluidTag = fluid != null ? fluid.toTagGeneric() : new CompoundTag();
        this.amount = amount;
        this.filterTag = filter != null ? filter.toTagGeneric() : new CompoundTag();
        this.online = online;
    }

    private FluidSyncPacket(BlockPos pos, CompoundTag fluidTag, long amount, CompoundTag filterTag, boolean online) {
        this.pos = pos;
        this.fluidTag = fluidTag;
        this.amount = amount;
        this.filterTag = filterTag;
        this.online = online;
    }

    @Override
    public void write(FluidSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeNbt(msg.fluidTag);
        buf.writeLong(msg.amount);
        buf.writeNbt(msg.filterTag);
        buf.writeBoolean(msg.online);
    }

    @Override
    public FluidSyncPacket read(FriendlyByteBuf buf) {
        return new FluidSyncPacket(buf.readBlockPos(), buf.readNbt(), buf.readLong(), buf.readNbt(), buf.readBoolean());
    }

    @Override
    public void onMessage(FluidSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        (ctx.get()).enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                AbstractContainerMenu patt2123$temp = mc.player.containerMenu;
                if (patt2123$temp instanceof BulkFluidTankMenu) {
                    BulkFluidTankMenu menu = (BulkFluidTankMenu)patt2123$temp;
                    AEFluidKey fluid = msg.fluidTag != null && !msg.fluidTag.isEmpty() ? AEFluidKey.fromTag(msg.fluidTag) : null;
                    AEFluidKey filter = msg.filterTag != null && !msg.filterTag.isEmpty() ? AEFluidKey.fromTag(msg.filterTag) : null;
                    menu.updateClientData(msg.pos, fluid, msg.amount, filter, msg.online);
                }

            }
        });
        (ctx.get()).setPacketHandled(true);
    }
}
