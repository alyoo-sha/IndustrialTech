package org.mod.industrialtech_ae.client.gui.widget;

import appeng.api.stacks.AEItemKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.mod.nova_core.menu.MachineLayout;
import org.mod.nova_core.ui.api.ItemCell;
import org.mod.nova_core.ui.context.UiContext;
import org.mod.nova_core.ui.graphics.UiGraphics;
import org.mod.nova_core.ui.input.PointerEvent;
import org.mod.nova_core.ui.minecraft.McItem;
import org.mod.nova_core.ui.overlay.TooltipBubble;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

// Слот с предметом AE2: предмет и подсказка запрашиваются каждый кадр, по клику вызывается обработчик
// An AE2 item slot: the item and tooltip are polled every frame, a click calls the handler
public class AeItemSlotWidget extends ItemCell {
    private static final int ANY_BUTTON = -1;

    private final Supplier<AEItemKey> key;
    private final int acceptedButton;
    private final IntConsumer onClick;

    // acceptedButton: код кнопки мыши (MouseButton.*) или -1, если подходит любая
    // acceptedButton: a mouse button code (MouseButton.*) or -1 to accept any
    public AeItemSlotWidget(int x, int y, Supplier<AEItemKey> key, Supplier<List<Component>> tooltip,
                            int acceptedButton, IntConsumer onClick) {
        this.key = key;
        this.acceptedButton = acceptedButton;
        this.onClick = onClick;

        setBounds(x, y, MachineLayout.SLOT, MachineLayout.SLOT);
        setSlotBackground(true);
        setTooltip(() -> buildTooltip(tooltip));
    }

    private ItemStack currentStack() {
        AEItemKey current = key.get();
        if (current == null) return ItemStack.EMPTY;

        ItemStack stack = current.toStack();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    // Своя подсказка; если её нет, но предмет есть, показываем обычную подсказку предмета
    // The custom tooltip; if there is none but the item exists, show the regular item tooltip
    private TooltipBubble buildTooltip(Supplier<List<Component>> tooltip) {
        TooltipBubble custom = AeTooltips.bubble(tooltip == null ? null : tooltip.get());
        if (custom != null) return custom;

        ItemStack stack = currentStack();
        if (stack.isEmpty()) return null;
        return new TooltipBubble(UiContext.platform().itemTooltip(McItem.of(stack)));
    }

    @Override
    protected void renderSelf(UiGraphics g, int mouseX, int mouseY, float partialTick) {
        set(McItem.of(currentStack()), false);
        super.renderSelf(g, mouseX, mouseY, partialTick);
    }

    @Override
    protected void onPointerDown(PointerEvent e) {
        int button = e.getButton();
        if (acceptedButton != ANY_BUTTON && button != acceptedButton) return;

        onClick.accept(button);
        e.stopPropagation();
    }
}