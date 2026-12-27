package dev.kyloware.features.hud;

import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

public class TotemsHud extends HudElement {
    public TotemsHud() {
        super("Totems", "Displays totem count.");
        this.y = 48;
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
        String text = "Totems: " + count;
        this.width = MC.font.width(text) + 4;
        this.height = 10;
        int px = this.x;
        int py = this.y;
        graphics.fill(px - 2, py - 2, px + this.width + 2, py + this.height + 2, 0x55000000);
        graphics.drawString(MC.font, Component.literal(text), px, py, 0xFFFFFFFF, true);
    }
}