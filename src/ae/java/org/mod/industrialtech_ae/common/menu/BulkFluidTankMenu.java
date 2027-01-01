package org.mod.industrialtech_ae.common.menu;

import appeng.api.stacks.AEFluidKey;
import org.jetbrains.annotations.NotNull;
import org.mod.industrialtech_ae.integration.ae2.GenericAeKeyStorage;
import org.mod.industrialtech_ae.common.entity.BulkFluidTankBlockEntity;
import org.mod.industrialtech_ae.core.init.IAeModBlock;
import org.mod.industrialtech_ae.core.init.IAeModMenu;
import org.mod.industrialtech_ae.core.init.IAeModNetworking;
import org.mod.industrialtech_ae.common.network.FluidSyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.mod.nova_core.menu.MachineLayout;
import org.mod.nova_core.menu.NovaMachineMenu;

public class BulkFluidTankMenu extends NovaMachineMenu {
    private final BulkFluidTankBlockEntity blockEntity;
    private final Level level;
    private final BlockPos pos;
    private AEFluidKey clientFluid;
    private long clientAmount;
    private AEFluidKey clientFilter;
    private boolean clientOnline;

    public BulkFluidTankMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, getBlockEntity(inv, extraData));
    }
    // Рабочая область без слотов машины: инвентарь игрока Nova добавляет сам
    // A work area without machine slots: Nova adds the player inventory itself
    public static final MachineLayout LAYOUT = new MachineLayout(176, 92);

    public BulkFluidTankMenu(int containerId, Inventory inv, BulkFluidTankBlockEntity blockEntity) {
        super(IAeModMenu.BULK_FLUID_TANK_MENU.get(), containerId, LAYOUT);
        this.blockEntity = blockEntity;
        this.level = inv.player.level();
        this.pos = blockEntity.getBlockPos();
        addPlayerInventory(inv);
        Player var5 = inv.player;
        if (var5 instanceof ServerPlayer serverPlayer) {
            this.syncToClient(serverPlayer);
        } else {
            GenericAeKeyStorage<AEFluidKey> storage = blockEntity.getStorage();
            this.clientFluid = storage.getStoredKey();
            this.clientAmount = storage.getAmount();
            this.clientFilter = storage.getFilterKey();
            this.clientOnline = blockEntity.isOnline();
        }

    }

    private static BulkFluidTankBlockEntity getBlockEntity(Inventory inv, FriendlyByteBuf extraData) {
        if (extraData == null) {
            throw new IllegalStateException("Missing menu extra data for BulkFluidTankMenu");
        } else {
            BlockPos pos = extraData.readBlockPos();
            BlockEntity be = inv.player.level().getBlockEntity(pos);
            if (be instanceof BulkFluidTankBlockEntity) {
                return (BulkFluidTankBlockEntity)be;
            } else {
                String var10002 = String.valueOf(pos);
                throw new IllegalStateException("Block entity at " + var10002 + " is not BulkFluidTankBlockEntity: " + (be));
            }
        }
    }

    public void syncToClient(ServerPlayer serverPlayer) {
        GenericAeKeyStorage<AEFluidKey> storage = this.blockEntity.getStorage();
        IAeModNetworking.sendToPlayer(new FluidSyncPacket(this.pos, storage.getStoredKey(), storage.getAmount(), storage.getFilterKey(), this.blockEntity.isOnline()), serverPlayer);
    }

    public void updateClientData(BlockPos pos, AEFluidKey fluid, long amount, AEFluidKey filter, boolean online) {
        if (this.pos.equals(pos)) {
            this.clientFluid = fluid;
            this.clientAmount = amount;
            this.clientFilter = filter;
            this.clientOnline = online;
        }
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    public AEFluidKey getFluid() {
        return this.clientFluid;
    }

    public long getAmount() {
        return this.clientAmount;
    }

    public AEFluidKey getFilter() {
        return this.clientFilter;
    }

    public boolean isOnline() {
        return this.clientOnline;
    }

    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack result;
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        } else {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();
            int playerInvStart = 0;
            int playerInvEnd = 27;
            int hotbarStart = 27;
            int hotbarEnd = 36;
            if (index < playerInvEnd) {
                if (!this.moveItemStackTo(stackInSlot, hotbarStart, hotbarEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (index >= hotbarEnd) {
                    return ItemStack.EMPTY;
                }

                if (!this.moveItemStackTo(stackInSlot, playerInvStart, playerInvEnd, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            slot.onTake(player, stackInSlot);
            return result;
        }
    }

    public boolean stillValid(@NotNull Player player) {
        return stillValid(ContainerLevelAccess.create(this.level, this.pos), player, IAeModBlock.BULK_FLUID_TANK.get());
    }
}
