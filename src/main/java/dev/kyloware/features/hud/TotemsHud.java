package dev.kyloware.features.hud;

import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import dev.kyloware.ui.UiDraw;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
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
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.is(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        GuiGraphics graphics = signal.getGraphics();
        String text = String.valueOf(count);
        this.width = 18 + MC.font.width(text) + 4;
        this.height = 16;
        int px = this.x;
        int py = this.y;
        UiDraw.fillRounded(graphics, px - 2, py - 2, this.width + 4, this.height + 4, Math.min(UiStyle.cornerRadius(), 3), UiStyle.hudBackground());
        graphics.fill(px, py, px + 1, py + this.height, UiStyle.primary());
        graphics.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), px + 2, py);
        graphics.drawString(MC.font, Component.literal(text), px + 20, py + 4, UiStyle.text(), true);
    }
}