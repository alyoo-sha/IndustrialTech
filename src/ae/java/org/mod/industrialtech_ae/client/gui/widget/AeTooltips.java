package org.mod.industrialtech_ae.client.gui.widget;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.mod.nova_core.ui.minecraft.McText;
import org.mod.nova_core.ui.overlay.TooltipBubble;

import java.util.List;

// Подсказка из списка строк Component; строки соединяются переводом строки, стили сохраняются
// A tooltip from a list of Component lines; lines are joined by a line break, styles are kept
public final class AeTooltips {
    private static final int MAX_WIDTH = 300;

    private AeTooltips() {}

    // null или пустой список = подсказки нет / null or an empty list = no tooltip
    public static TooltipBubble bubble(List<Component> lines) {
        if (lines == null || lines.isEmpty()) return null;

        MutableComponent joined = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) joined.append("\n");
            joined.append(lines.get(i));
        }
        return new TooltipBubble(McText.of(joined)).setMaxWidth(MAX_WIDTH);
    }
}