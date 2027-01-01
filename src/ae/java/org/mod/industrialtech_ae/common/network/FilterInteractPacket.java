package org.mod.industrialtech_ae.common.network;

import appeng.api.stacks.AEFluidKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.network.NetworkEvent;
import org.mod.industrialtech_ae.common.entity.BulkFluidTankBlockEntity;
import org.mod.nova_core.nlib.network.message.Message;

import java.util.function.Supplier;

public class FilterInteractPacket extends Message<FilterInteractPacket> {
    private final BlockPos pos;

    // Конструктор-прототип (нужен для регистрации)
    public FilterInteractPacket() {
        this(BlockPos.ZERO);
    }

    public FilterInteractPacket(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public void write(FilterInteractPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
    }

    @Override
    public FilterInteractPacket read(FriendlyByteBuf buf) {
        return new FilterInteractPacket(buf.readBlockPos());
    }

    @Override
    public void onMessage(FilterInteractPacket msg, Supplier<NetworkEvent.Context> ctx) {
        (ctx.get()).enqueueWork(() -> {
            ServerPlayer player = (ctx.get()).getSender();
            if (player != null) {
                if (!(player.distanceToSqr((double)msg.pos.getX() + (double)0.5F, (double)msg.pos.getY() + (double)0.5F, (double)msg.pos.getZ() + (double)0.5F) > (double)64.0F)) {
                    BlockEntity patt1482$temp = player.level().getBlockEntity(msg.pos);
                    if (patt1482$temp instanceof BulkFluidTankBlockEntity) {
                        BulkFluidTankBlockEntity be = (BulkFluidTankBlockEntity)patt1482$temp;
                        ItemStack carried = player.containerMenu.getCarried();
                        ItemStack held = carried.isEmpty() ? player.getItemInHand(InteractionHand.MAIN_HAND) : carried;
                        if (held.isEmpty()) {
                            be.getStorage().setFilter(null);
                            be.onStorageChanged();
                        } else {
                            FluidUtil.getFluidContained(held).ifPresent((fluidStack) -> {
                                if (!fluidStack.isEmpty()) {
                                    be.getStorage().setFilter(AEFluidKey.of(fluidStack.getFluid()));
                                    be.onStorageChanged();
                                }

                            });
                        }
                    }
                }
            }
        });
        (ctx.get()).setPacketHandled(true);
    }
}
