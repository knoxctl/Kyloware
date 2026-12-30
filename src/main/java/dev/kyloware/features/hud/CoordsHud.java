package dev.kyloware.features.hud;

import dev.kyloware.client.GameAccess;
import dev.kyloware.client.LabeledEntry;
import dev.kyloware.feature.HudElement;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.signals.HudDrawSignal;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class CoordsHud extends HudElement {
    public enum Align implements LabeledEntry {
        LEFT("Left"), CENTER("Center"), RIGHT("Right");

        private final String name;
        Align(String name) { this.name = name; }
        @Override public String getName() { return name; }
        @Override public String toString() { return name; }
    }

    private final BoolOption directionOption;
    private final ChoiceOption<Align> alignOption;

    public CoordsHud() {
        super("Coords", "Displays player coordinates.");
        this.y = 30;
        this.directionOption = this.add(new BoolOption("Direction", true));
        this.alignOption = this.add(new ChoiceOption<>("Align", Align.LEFT));
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (GameAccess.MC.player == null) return;
        GuiGraphics g = signal.getGraphics();
        String text = String.format("%.1f, %.1f, %.1f", MC.player.getX(), MC.player.getY(), MC.player.getZ());
        if (this.directionOption.getValue()) text += " | " + MC.player.getDirection().getName();
        this.width = MC.font.width(text);
        this.height = 10;
        int x;
        if (this.customPosition) {
            x = this.x;
        } else {
            Align a = this.alignOption.getValue();
            if (a == Align.LEFT) x = 6;
            else if (a == Align.RIGHT) x = g.guiWidth() - this.width - 6;
            else x = (g.guiWidth() - this.width) / 2;
            this.x = x;
        }
        g.drawString(MC.font, Component.literal(text), x, this.y, UiStyle.text(), true);
    }
}