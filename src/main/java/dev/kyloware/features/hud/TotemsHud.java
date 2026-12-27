package dev.kyloware.features.hud;

import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class TotemsHud extends HudElement {
    public TotemsHud() {
        super("Totems", "Displays totem count.");
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (MC.player == null) {
            return;
        }
        int count = 0;
        var inventory = MC.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.is(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        GuiGraphics graphics = signal.getGraphics();
        int x = 6;
        int y = 48;
        String text = "Totems: " + count;
        int width = MC.font.width(text) + 6;
        graphics.fill(x - 2, y - 2, x + width, y + 10, 0x55000000);
        graphics.drawString(MC.font, Component.literal(text), x, y, 0xFFFFFFFF, true);
    }
}