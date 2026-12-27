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
import org.joml.Matrix3x2fStack;

public class WatermarkHud extends HudElement {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("kyloware", "textures/ui/logo.png");
    private static final int TEX_SIZE = 256;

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
        int size = 20;
        String text = this.textOption.getValue();
        if (this.versionOption.getValue()) {
            text = text + " v" + KyloWare.VERSION;
        }
        int textWidth = MC.font.width(text);
        this.width = size + 4 + textWidth;
        this.height = size;
        int px = this.x;
        int py = this.y;
        graphics.fill(px - 2, py - 2, px + this.width + 2, py + this.height + 2, 0x55000000);
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate((float) px, (float) py);
        pose.scale((float) size / (float) TEX_SIZE, (float) size / (float) TEX_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0.0F, 0.0F, TEX_SIZE, TEX_SIZE, TEX_SIZE, TEX_SIZE);
        pose.popMatrix();
        int textX = px + size + 4;
        int textY = py + (size - 8) / 2;
        graphics.drawString(MC.font, Component.literal(text), textX, textY, 0xFFFFFFFF, true);
    }
}