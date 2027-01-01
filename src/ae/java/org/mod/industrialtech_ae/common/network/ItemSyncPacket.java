package org.mod.industrialtech_ae.common.network;

import appeng.api.stacks.AEItemKey;
import org.mod.industrialtech_ae.common.menu.BulkItemChestMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent;
import org.mod.nova_core.nlib.network.message.Message;

import java.util.function.Supplier;

public class ItemSyncPacket extends Message<ItemSyncPacket> {
    private final BlockPos pos;
    private final CompoundTag itemTag;
    private final long amount;
    private final CompoundTag filterTag;
    private final boolean online;

    // Конструктор-прототип (нужен для регистрации); приведения типов обязательны,
    // т.к. есть второй, приватный, конструктор с CompoundTag
    public ItemSyncPacket() {
        this(BlockPos.ZERO, (AEItemKey) null, 0L, (AEItemKey) null, false);
    }

    public ItemSyncPacket(BlockPos pos, AEItemKey item, long amount, AEItemKey filter, boolean online) {
        this.pos = pos;
        this.itemTag = item != null ? item.toTagGeneric() : new CompoundTag();
        this.amount = amount;
        this.filterTag = filter != null ? filter.toTagGeneric() : new CompoundTag();
        this.online = online;
    }

    private ItemSyncPacket(BlockPos pos, CompoundTag itemTag, long amount, CompoundTag filterTag, boolean online) {
        this.pos = pos;
        this.itemTag = itemTag;
        this.amount = amount;
        this.filterTag = filterTag;
        this.online = online;
    }

    @Override
    public void write(ItemSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeNbt(msg.itemTag);
        buf.writeLong(msg.amount);
        buf.writeNbt(msg.filterTag);
        buf.writeBoolean(msg.online);
    }

    @Override
    public ItemSyncPacket read(FriendlyByteBuf buf) {
        return new ItemSyncPacket(buf.readBlockPos(), buf.readNbt(), buf.readLong(), buf.readNbt(), buf.readBoolean());
    }

    @Override
    public void onMessage(ItemSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        (ctx.get()).enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                AbstractContainerMenu patt2104$temp = mc.player.containerMenu;
                if (patt2104$temp instanceof BulkItemChestMenu) {
                    BulkItemChestMenu menu = (BulkItemChestMenu)patt2104$temp;
                    AEItemKey item = msg.itemTag != null && !msg.itemTag.isEmpty() ? AEItemKey.fromTag(msg.itemTag) : null;
                    AEItemKey filter = msg.filterTag != null && !msg.filterTag.isEmpty() ? AEItemKey.fromTag(msg.filterTag) : null;
                    menu.updateClientData(msg.pos, item, msg.amount, filter, msg.online);
                }

            }
        });
        (ctx.get()).setPacketHandled(true);
    }
}
