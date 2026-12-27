package dev.kyloware.features.hud;

import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.HudElement;
import dev.kyloware.option.BoolOption;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CoordsHud extends HudElement {
    private final BoolOption directionOption;

    public CoordsHud() {
        super("Coords", "Displays player coordinates.");
        this.y = 30;
        this.directionOption = this.add(new BoolOption("Direction", true));
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (GameAccess.MC.player == null) {
            return;
        }
        GuiGraphics graphics = signal.getGraphics();
        String text = String.format("%.1f, %.1f, %.1f", MC.player.getX(), MC.player.getY(), MC.player.getZ());
        if (this.directionOption.getValue()) {
            text = text + " | " + MC.player.getDirection().getName();
        }
        this.width = MC.font.width(text) + 4;
        this.height = 10;
        int px = this.x;
        int py = this.y;
        graphics.fill(px - 2, py - 2, px + this.width + 2, py + this.height + 2, 0x55000000);
        graphics.drawString(MC.font, Component.literal(text), px, py, 0xFFFFFFFF, true);
    }
}