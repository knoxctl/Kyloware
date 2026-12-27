package dev.kyloware.ui.screens;

import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen implements GameAccess {
    private HudElement dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<HudElement> activeElements() {
        List<HudElement> result = new ArrayList<>();
        if (ClientServices.featureRegistry == null) {
            return result;
        }
        for (Feature feature : ClientServices.featureRegistry.getAll()) {
            if (feature instanceof HudElement hud && hud.isToggled()) {
                result.add(hud);
            }
        }
        return result;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x66000000);
        if (this.dragging != null) {
            this.dragging.setX(mouseX - this.dragOffsetX);
            this.dragging.setY(mouseY - this.dragOffsetY);
        }
        GameAccess.SIGNALS.dispatch(new HudDrawSignal(graphics));
        for (HudElement element : this.activeElements()) {
            int x = element.getX() - 2;
            int y = element.getY() - 2;
            int w = element.getWidth() + 4;
            int h = element.getHeight() + 4;
            graphics.fill(x, y, x + w, y + 1, 0xFFFFAA00);
            graphics.fill(x, y + h - 1, x + w, y + h, 0xFFFFAA00);
            graphics.fill(x, y, x + 1, y + h, 0xFFFFAA00);
            graphics.fill(x + w - 1, y, x + w, y + h, 0xFFFFAA00);
        }
        graphics.drawString(MC.font, "Drag HUD widgets | ESC or Right Alt: save & close", 6, this.height - 12, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return false;
        }
        List<HudElement> list = this.activeElements();
        for (int i = list.size() - 1; i >= 0; i--) {
            HudElement element = list.get(i);
            int x = element.getX() - 2;
            int y = element.getY() - 2;
            int w = element.getWidth() + 4;
            int h = element.getHeight() + 4;
            if (event.x() >= x && event.x() <= x + w && event.y() >= y && event.y() <= y + h) {
                this.dragging = element;
                this.dragOffsetX = (int) event.x() - element.getX();
                this.dragOffsetY = (int) event.y() - element.getY();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || event.key() == GLFW.GLFW_KEY_RIGHT_ALT) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (ClientServices.configManager != null) {
            ClientServices.configManager.save();
        }
        super.onClose();
    }
}