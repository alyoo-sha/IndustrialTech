package org.mod.industrialtech_ae.common.network;

import appeng.api.stacks.AEItemKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;
import org.mod.industrialtech_ae.common.entity.BulkItemChestBlockEntity;
import org.mod.nova_core.nlib.network.message.Message;

import java.util.function.Supplier;

public class ItemFilterInteractPacket extends Message<ItemFilterInteractPacket> {
    private final BlockPos pos;

    // Конструктор-прототип (нужен для регистрации)
    public ItemFilterInteractPacket() {
        this(BlockPos.ZERO);
    }

    public ItemFilterInteractPacket(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public void write(ItemFilterInteractPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
    }

    @Override
    public ItemFilterInteractPacket read(FriendlyByteBuf buf) {
        return new ItemFilterInteractPacket(buf.readBlockPos());
    }

    @Override
    public void onMessage(ItemFilterInteractPacket msg, Supplier<NetworkEvent.Context> ctx) {
        (ctx.get()).enqueueWork(() -> {
            ServerPlayer player = (ctx.get()).getSender();
            if (player != null) {
                if (!(player.distanceToSqr((double)msg.pos.getX() + (double)0.5F, (double)msg.pos.getY() + (double)0.5F, (double)msg.pos.getZ() + (double)0.5F) > (double)64.0F)) {
                    BlockEntity patt1460$temp = player.level().getBlockEntity(msg.pos);
                    if (patt1460$temp instanceof BulkItemChestBlockEntity) {
                        BulkItemChestBlockEntity be = (BulkItemChestBlockEntity)patt1460$temp;
                        ItemStack carried = player.containerMenu.getCarried();
                        ItemStack held = carried.isEmpty() ? player.getItemInHand(InteractionHand.MAIN_HAND) : carried;
                        if (held.isEmpty()) {
                            be.getStorage().setFilter(null);
                            be.onStorageChanged();
                        } else {
                            be.getStorage().setFilter(AEItemKey.of(held));
                            be.onStorageChanged();
                        }
                    }
                }
            }
        });
        (ctx.get()).setPacketHandled(true);
    }
}
