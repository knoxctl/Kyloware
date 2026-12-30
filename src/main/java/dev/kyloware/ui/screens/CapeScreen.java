package dev.kyloware.ui.screens;

import dev.kyloware.capes.CapeEntry;
import dev.kyloware.capes.CapeManager;
import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.ui.UiDraw;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class CapeScreen extends Screen implements GameAccess {
    private static final int CARD_W = 76;
    private static final int CARD_H = 96;
    private static final int GAP = 8;

    public CapeScreen() {
        super(Component.literal("Capes"));
        CapeManager.reload();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean rotatePreview() {
        return ClientServices.capesFeature == null || ClientServices.capesFeature.rotatePreviewOption.getValue();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, UiStyle.screenDim());
        graphics.drawString(MC.font, "Capes", 16, 14, UiStyle.text(), true);
        graphics.drawString(MC.font, CapeManager.getDirectory().toString(), 16, 26, UiStyle.textMuted(), true);

        int reloadX = this.width - 76;
        int reloadY = 12;
        UiDraw.fillRounded(graphics, reloadX, reloadY, 60, 16, Math.min(UiStyle.cornerRadius(), 4), UiStyle.moduleRow());
        graphics.drawString(MC.font, "Reload", reloadX + 10, reloadY + 4, UiStyle.text(), true);

        List<CapeEntry> entries = CapeManager.getEntries();
        if (entries.isEmpty()) {
            graphics.drawString(MC.font, "No capes found. Put .png files into config/kyloware/capes", 16, 46, UiStyle.textMuted(), true);
            return;
        }

        int cols = Math.max(2, (this.width - 32 + GAP) / (CARD_W + GAP));
        long now = System.currentTimeMillis();
        float angle = (now % 4000L) / 4000.0F * (float) (Math.PI * 2.0);
        int radius = Math.min(UiStyle.cornerRadius(), 5);

        for (int i = 0; i < entries.size(); i++) {
            CapeEntry entry = entries.get(i);
            int col = i % cols;
            int row = i / cols;
            int x = 16 + col * (CARD_W + GAP);
            int y = 46 + row * (CARD_H + GAP);

            boolean hovered = mouseX >= x && mouseX <= x + CARD_W && mouseY >= y && mouseY <= y + CARD_H;
            boolean selected = CapeManager.getSelected() == entry;
            int bg = selected ? UiStyle.moduleRow() : (hovered ? UiStyle.optionRow() : UiStyle.panel());
            UiDraw.fillRounded(graphics, x, y, CARD_W, CARD_H, radius, bg);
            graphics.fill(x + 4, y, x + CARD_W - 4, y + 2, selected ? UiStyle.primary() : UiStyle.secondary());

            float scaleX = 1.0F;
            if (this.rotatePreview()) {
                float phase = angle + i * 0.65F;
                scaleX = 0.35F + 0.65F * Math.abs((float) Math.cos(phase));
            }

            int cx = x + CARD_W / 2;
            int cy = y + CARD_H / 2 - 6;
            Matrix3x2fStack pose = graphics.pose();
            pose.pushMatrix();
            pose.translate((float) cx, (float) cy);
            pose.scale(scaleX, 1.0F);
            pose.translate((float) -cx, (float) -cy);
            graphics.blit(RenderPipelines.GUI_TEXTURED, entry.textureId(), cx - 16, cy - 32, 0.0F, 0.0F, 32, 64, 64, 64);
            pose.popMatrix();

            String name = entry.name();
            if (name.length() > 11) {
                name = name.substring(0, 10) + ".";
            }
            graphics.drawString(MC.font, name, x + 4, y + CARD_H - 14, UiStyle.text(), true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return false;
        }
        double mx = event.x();
        double my = event.y();

        int reloadX = this.width - 76;
        if (mx >= reloadX && mx <= reloadX + 60 && my >= 12 && my <= 28) {
            CapeManager.reload();
            return true;
        }

        List<CapeEntry> entries = CapeManager.getEntries();
        int cols = Math.max(2, (this.width - 32 + GAP) / (CARD_W + GAP));
        for (int i = 0; i < entries.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int x = 16 + col * (CARD_W + GAP);
            int y = 46 + row * (CARD_H + GAP);
            if (mx >= x && mx <= x + CARD_W && my >= y && my <= y + CARD_H) {
                CapeManager.select(entries.get(i));
                if (ClientServices.configManager != null) {
                    ClientServices.configManager.save();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}