package org.mod.industrialtech_ae.client.gui;

import appeng.api.stacks.AEItemKey;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import org.mod.industrialtech_ae.client.gui.widget.AeItemSlotWidget;
import org.mod.industrialtech_ae.client.gui.widget.AeTooltips;
import org.mod.industrialtech_ae.common.menu.BulkItemChestMenu;
import org.mod.industrialtech_ae.common.network.ItemFilterInteractPacket;
import org.mod.industrialtech_ae.common.network.ItemInteractPacket;
import org.mod.industrialtech_ae.core.init.IAeModNetworking;
import org.mod.industrialtech_ae.core.util.AmountFormatter;
import org.mod.nova_core.ui.api.LiveTextWidget;
import org.mod.nova_core.ui.api.Panel;
import org.mod.nova_core.ui.graphics.UiText;
import org.mod.nova_core.ui.input.MouseButton;
import org.mod.nova_core.ui.minecraft.McText;
import org.mod.nova_core.ui.minecraft.container.NovaMachineScreen;
import org.mod.nova_core.ui.overlay.TooltipBubble;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Экран хранилища предметов: статус сети, фильтр, количество и два слота (фильтр и содержимое). */
public class BulkItemChestScreen extends NovaMachineScreen<BulkItemChestMenu> {
    private static final int TEXT = 0xFFB8C4DC;
    private static final int PAD = 8;
    private static final int ROW_HEIGHT = 11;
    private static final int STATUS_Y = 19;
    private static final int FILTER_Y = 33;
    private static final int AMOUNT_Y = 47;
    private static final int SLOT_Y = 70;
    private static final int LABEL_WIDTH = 52;
    private static final int FILTER_SLOT_X = 62;
    private static final int STORAGE_SLOT_X = 150;

    public BulkItemChestScreen(BulkItemChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void buildMachine(Panel panel) {
        int contentWidth = BulkItemChestMenu.LAYOUT.machineWidth() - PAD * 2;

        panel.add(text(PAD, STATUS_Y, contentWidth, this::statusLine, null));
        panel.add(text(PAD, FILTER_Y, contentWidth, this::filterLine, () -> AeTooltips.bubble(filterTooltip())));
        panel.add(text(PAD, AMOUNT_Y, contentWidth, this::amountLine, () -> AeTooltips.bubble(amountTooltip())));
        panel.add(text(PAD, SLOT_Y + 3, LABEL_WIDTH,
                () -> McText.of(Component.translatable("gui.industrialtech_ae.filter").append(":")), null));

        panel.add(new AeItemSlotWidget(FILTER_SLOT_X, SLOT_Y, menu::getFilter, this::filterSlotTooltip, MouseButton.LEFT,
                button -> IAeModNetworking.sendToServer(new ItemFilterInteractPacket(menu.getBlockPos()))));
        panel.add(new AeItemSlotWidget(STORAGE_SLOT_X, SLOT_Y, this::storedKey, this::storedTooltip, -1,
                button -> IAeModNetworking.sendToServer(new ItemInteractPacket(menu.getBlockPos(), button == MouseButton.RIGHT))));
    }

    private LiveTextWidget text(int x, int y, int width, Supplier<UiText> source, Supplier<TooltipBubble> tooltip) {
        LiveTextWidget widget = new LiveTextWidget(x, y, width, ROW_HEIGHT, source, tooltip);
        widget.setColor(TEXT);
        return widget;
    }

    private UiText statusLine() {
        MutableComponent line = Component.translatable("gui.industrialtech_ae.status").append(": ");
        if (menu.isOnline()) {
            line.append(Component.translatable("gui.industrialtech_ae.online").withStyle(ChatFormatting.GREEN));
        } else {
            line.append(Component.translatable("gui.industrialtech_ae.offline").withStyle(ChatFormatting.RED));
        }
        return McText.of(line);
    }

    private UiText filterLine() {
        AEItemKey filter = menu.getFilter();
        if (filter == null) {
            return McText.of(Component.translatable("gui.industrialtech_ae.no_filter").withStyle(ChatFormatting.RED));
        }
        return McText.of(Component.translatable("gui.industrialtech_ae.contains").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(filter.getDisplayName().copy().withStyle(ChatFormatting.GREEN)));
    }

    private UiText amountLine() {
        if (menu.getItem() != null && menu.getAmount() != 0L) {
            return McText.of(Component.translatable("gui.industrialtech_ae.amount").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(AmountFormatter.formatItem(menu.getAmount(), true, ChatFormatting.AQUA)));
        }
        return McText.of(Component.translatable("gui.industrialtech_ae.empty").withStyle(ChatFormatting.DARK_RED));
    }

    private List<Component> filterTooltip() {
        AEItemKey filter = menu.getFilter();
        return filter == null ? null
                : Collections.singletonList(filter.getDisplayName().copy().withStyle(ChatFormatting.GREEN));
    }

    private List<Component> amountTooltip() {
        return menu.getItem() != null && menu.getAmount() >= 0L
                ? Collections.singletonList(AmountFormatter.formatWithSpaces(menu.getAmount(), ChatFormatting.AQUA))
                : null;
    }

    private List<Component> filterSlotTooltip() {
        AEItemKey filter = menu.getFilter();
        return filter != null
                ? Collections.singletonList(filter.getDisplayName().copy().withStyle(ChatFormatting.GREEN))
                : Collections.singletonList(Component.translatable("gui.industrialtech_ae.no_filter").withStyle(ChatFormatting.RED));
    }

    private AEItemKey storedKey() {
        return menu.getAmount() > 0L ? menu.getItem() : null;
    }

    private List<Component> storedTooltip() {
        if (menu.getItem() != null && menu.getAmount() > 0L) {
            return List.of(menu.getItem().getDisplayName().copy().withStyle(ChatFormatting.GREEN),
                    AmountFormatter.formatItem(menu.getAmount(), true, ChatFormatting.AQUA));
        }
        return Collections.singletonList(Component.translatable("gui.industrialtech_ae.empty").withStyle(ChatFormatting.DARK_RED));
    }
}