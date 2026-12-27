package dev.kyloware.signals;

import net.minecraft.client.gui.GuiGraphics;

public class HudDrawSignal {
    private final GuiGraphics graphics;

    public HudDrawSignal(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    public GuiGraphics getGraphics() {
        return this.graphics;
    }
}