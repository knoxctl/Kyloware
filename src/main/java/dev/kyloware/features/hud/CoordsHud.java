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
        this.directionOption = this.add(new BoolOption("Direction", true));
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (GameAccess.MC.player == null) {
            return;
        }
        GuiGraphics graphics = signal.getGraphics();
        int x = 6;
        int y = 30;
        String text = String.format("%.1f, %.1f, %.1f", MC.player.getX(), MC.player.getY(), MC.player.getZ());
        if (this.directionOption.getValue()) {
            text = text + " | " + MC.player.getDirection().getName();
        }
        int width = MC.font.width(text) + 6;
        graphics.fill(x - 2, y - 2, x + width, y + 10, 0x55000000);
        graphics.drawString(MC.font, Component.literal(text), x, y, 0xFFFFFFFF, true);
    }
}