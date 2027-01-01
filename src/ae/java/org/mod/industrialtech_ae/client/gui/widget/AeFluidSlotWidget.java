package org.mod.industrialtech_ae.client.gui.widget;

import appeng.api.stacks.AEFluidKey;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.mod.nova_core.menu.MachineLayout;
import org.mod.nova_core.ui.component.Widget;
import org.mod.nova_core.ui.graphics.UiGraphics;
import org.mod.nova_core.ui.input.PointerEvent;
import org.mod.nova_core.ui.minecraft.McGraphics;
import org.mod.nova_core.ui.overlay.Tooltips;
import org.mod.nova_core.ui.style.SlotStyle;
import org.mod.nova_core.ui.style.Styles;
import org.mod.nova_core.ui.theme.ThemeManager;

import java.util.List;
import java.util.function.Supplier;

// Слот с жидкостью AE2: рисует «стоячую» текстуру жидкости с её оттенком
// An AE2 fluid slot: draws the fluid's still texture with its tint
public class AeFluidSlotWidget extends Widget {
    private static final int FLUID_SIZE = 16;

    private final Supplier<AEFluidKey> fluid;
    private final int acceptedButton;
    private final Runnable onClick;

    // acceptedButton: код кнопки мыши (MouseButton.*) / acceptedButton: a mouse button code (MouseButton.*)
    public AeFluidSlotWidget(int x, int y, Supplier<AEFluidKey> fluid, Supplier<List<Component>> tooltip,
                             int acceptedButton, Runnable onClick) {
        super(x, y, MachineLayout.SLOT, MachineLayout.SLOT);
        this.fluid = fluid;
        this.acceptedButton = acceptedButton;
        this.onClick = onClick;

        Tooltips.attach(this, () -> AeTooltips.bubble(tooltip == null ? null : tooltip.get()), 0L);
    }

    @Override
    protected void renderSelf(UiGraphics g, int mouseX, int mouseY, float partialTick) {
        int ax = absX();
        int ay = absY();
        int w = getWidth();
        int h = getHeight();

        // Фон слота и подсветка: как у ItemCell / Slot background and highlight: like ItemCell
        SlotStyle slot = ThemeManager.current().get(Styles.SLOT);
        float inset = slot.inset();
        g.fillRounded(ax + inset, ay + inset, ax + w - inset, ay + h - inset, slot.radius(), slot.background());
        if (isHovered()) {
            g.fillRounded(ax + inset, ay + inset, ax + w - inset, ay + h - inset, slot.radius(), slot.highlight());
        }

        AEFluidKey key = fluid.get();
        if (key == null || !(g instanceof McGraphics mc)) return;

        GuiGraphics raw = mc.raw();
        FluidStack stack = new FluidStack(key.getFluid(), 1);
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(stack.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(extensions.getStillTexture(stack));

        int tint = extensions.getTintColor(stack);
        // Часть модов отдаёт оттенок без альфы: считаем такой цвет непрозрачным
        // Some mods return the tint without alpha: treat such a color as opaque
        int alpha = (tint >>> 24) == 0 ? 255 : tint >>> 24;

        raw.flush();
        RenderSystem.enableBlend();
        raw.setColor((tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F, (tint & 255) / 255.0F, alpha / 255.0F);
        raw.blit(ax + (w - FLUID_SIZE) / 2, ay + (h - FLUID_SIZE) / 2, 0, FLUID_SIZE, FLUID_SIZE, sprite);
        raw.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    @Override
    protected void onPointerDown(PointerEvent e) {
        if (e.getButton() != acceptedButton) return;

        onClick.run();
        e.stopPropagation();
    }
}