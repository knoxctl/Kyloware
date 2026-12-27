package dev.kyloware.features.hud;

import dev.kyloware.KyloWare;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.HudElement;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.TextOption;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class WatermarkHud extends HudElement {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("kyloware", "textures/ui/logo.png");

    private final BoolOption versionOption;
    private final TextOption textOption;

    public WatermarkHud() {
        super("Watermark", "Displays client watermark.");
        this.versionOption = this.add(new BoolOption("Version", true));
        this.textOption = this.add(new TextOption("Text", "KyloWare"));
    }

    @Override
    protected void render(HudDrawSignal signal) {
        GuiGraphics graphics = signal.getGraphics();
        int x = 6;
        int y = 6;
        int size = 18;

        graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0, 0, size, size, 128, 128);

        String text = this.textOption.getValue();
        if (this.versionOption.getValue()) {
            text = text + " v" + KyloWare.VERSION;
        }

        int textX = x + size + 4;
        int textY = y + (size - 8) / 2;
        graphics.drawString(GameAccess.MC.font, Component.literal(text), textX, textY, 0xFFFFFFFF, true);
    }
}