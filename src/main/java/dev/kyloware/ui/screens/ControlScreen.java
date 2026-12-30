package dev.kyloware.ui.screens;

import dev.kyloware.KyloWare;
import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.Hotkey;
import dev.kyloware.feature.HudElement;
import dev.kyloware.features.client.KeybindsFeature;
import dev.kyloware.option.ActionOption;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.option.ColorOption;
import dev.kyloware.option.HotkeyOption;
import dev.kyloware.option.Option;
import dev.kyloware.option.RangeOption;
import dev.kyloware.ui.UiDraw;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ControlScreen extends Screen implements GameAccess {
    private static final int PANEL_W = 104;
    private static final int HEADER_H = 15;
    private static final int ROW_H = 13;
    private static final int OPTION_H = 11;
    private static final int HUD_HEADER_H = 13;
    private static final int PANEL_GAP = 4;

    private final Map<FeatureCategory, PanelState> panels = new LinkedHashMap<>();
    private double scrollY;
    private double scrollVelocity;
    private long lastFrameNanos;
    private Feature bindingFeature;
    private HotkeyOption bindingOption;
    private RangeOption draggingRange;
    private int dragRangeX;
    private int dragRangeWidth;

    public ControlScreen() {
        super(Component.literal(KyloWare.NAME));
        int x = 8;
        for (FeatureCategory category : FeatureCategory.values()) {
            this.panels.put(category, new PanelState(category, x, 8));
            x += PANEL_W + PANEL_GAP;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<Feature> features(FeatureCategory category) {
        return ClientServices.featureRegistry == null ? List.of() : ClientServices.featureRegistry.getByCategory(category);
    }

    private List<Feature> normalFeatures(FeatureCategory category) {
        List<Feature> r = new ArrayList<>();
        for (Feature f : this.features(category)) {
            if (!(f instanceof HudElement)) r.add(f);
        }
        return r;
    }

    private List<Feature> hudFeatures(FeatureCategory category) {
        List<Feature> r = new ArrayList<>();
        for (Feature f : this.features(category)) {
            if (f instanceof HudElement) r.add(f);
        }
        return r;
    }

    private int fullOptionsHeight(Feature f) {
        int n = 1;
        for (Option<?> o : f.getOptions()) {
            if (o.isVisible()) n++;
        }
        return n * OPTION_H;
    }

    private int blockHeight(Feature f, PanelState p) {
        int h = ROW_H;
        if (f == p.expanded) h += Math.round(this.fullOptionsHeight(f) * p.expansion);
        return h;
    }

    private int contentHeight(PanelState p) {
        int h = 0;
        for (Feature f : this.normalFeatures(p.category)) h += this.blockHeight(f, p);
        if (p.category == FeatureCategory.CLIENT) {
            h += HUD_HEADER_H;
            int hc = 0;
            for (Feature f : this.hudFeatures(p.category)) hc += this.blockHeight(f, p);
            h += Math.round(hc * p.hudOpen);
        }
        return h;
    }

    private int computeHeight(PanelState p) {
        return HEADER_H + Math.round(this.contentHeight(p) * p.open);
    }

    private String trim(String text, int max) {
        if (MC.font.width(text) <= max) return text;
        String s = text;
        while (s.length() > 3 && MC.font.width(s + "...") > max) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    private String format(Option<?> o) {
        if (o instanceof ActionOption) return "[Click]";
        if (o instanceof ColorOption c) return String.format("#%06X", c.getValue() & 0x00FFFFFF);
        if (o instanceof HotkeyOption h) return h.getDisplayName();
        Object v = o.getValue();
        if (v instanceof Double d) return String.format("%.2f", d);
        return String.valueOf(v);
    }

    private int renderRow(GuiGraphics g, int px, int rowY, Feature f, PanelState p) {
        int radius = Math.min(UiStyle.cornerRadius(), 4);
        if (f.isToggled()) {
            UiDraw.fillRounded(g, px + 3, rowY, PANEL_W - 6, ROW_H - 2, radius, UiStyle.withAlpha(UiStyle.primary(), 110));
        }
        String label = f.getName();
        if (f.getInfo() != null) label = label + " [" + f.getInfo() + "]";
        g.drawString(MC.font, this.trim(label, PANEL_W - 8), px + 5, rowY + 2, UiStyle.text(), true);
        rowY += ROW_H;
        if (f == p.expanded && p.expansion > 0.01F) {
            int visibleH = Math.round(this.fullOptionsHeight(f) * p.expansion);
            if (visibleH > 0) {
                g.enableScissor(px + 2, rowY, px + PANEL_W - 2, rowY + visibleH);
                int oy = rowY;
                for (Option<?> o : f.getOptions()) {
                    if (!o.isVisible()) continue;
                    String text = o.getName() + ": " + this.format(o);
                    g.drawString(MC.font, this.trim(text, PANEL_W - 10), px + 6, oy + 1, UiStyle.textMuted(), true);
                    oy += OPTION_H;
                }
                String bind = "Bind: " + (f.getHotkey().isUnbound() ? "None" : f.getHotkey().getDisplayName());
                g.drawString(MC.font, this.trim(bind, PANEL_W - 10), px + 6, oy + 1, 0xFFFFD37A, true);
                g.disableScissor();
            }
            rowY += visibleH;
        }
        return rowY;
    }

    private void applyRange(double mouseX, RangeOption o) {
        double t = (mouseX - this.dragRangeX) / Math.max(1.0, this.dragRangeWidth);
        t = Math.max(0.0, Math.min(1.0, t));
        double min = o.getMinimumValue();
        double max = o.getMaximumValue();
        double v = min + (max - min) * t;
        double step = o.getStep();
        if (step > 0) v = Math.round(v / step) * step;
        v = Math.max(min, Math.min(max, v));
        o.setValue(v);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        double dt = this.lastFrameNanos == 0L ? 0.016 : Math.min(0.05, (now - this.lastFrameNanos) / 1_000_000_000.0);
        this.lastFrameNanos = now;
        if (this.draggingRange != null) {
            if (GLFW.glfwGetMouseButton(MC.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) {
                this.applyRange(mouseX, this.draggingRange);
            } else {
                this.draggingRange = null;
            }
        }
        for (PanelState p : this.panels.values()) {
            float te = (p.expanded != null && !p.closing) ? 1.0F : 0.0F;
            p.expansion += (te - p.expansion) * Math.min(1.0F, (float) dt * 18.0F);
            if (p.closing && p.expansion < 0.02F) { p.expanded = null; p.closing = false; p.expansion = 0.0F; }
            float to = p.collapsed ? 0.0F : 1.0F;
            p.open += (to - p.open) * Math.min(1.0F, (float) dt * 14.0F);
            float th = p.hudCollapsed ? 0.0F : 1.0F;
            p.hudOpen += (th - p.hudOpen) * Math.min(1.0F, (float) dt * 14.0F);
        }
        int maxBottom = 0;
        for (PanelState p : this.panels.values()) {
            p.height = this.computeHeight(p);
            maxBottom = Math.max(maxBottom, p.y + p.height + 10);
        }
        double maxScroll = Math.max(0.0, maxBottom - (this.height - 10));
        this.scrollVelocity *= Math.exp(-9.0 * dt);
        this.scrollY += this.scrollVelocity * dt;
        if (this.scrollY < 0) { this.scrollY = 0; if (this.scrollVelocity < 0) this.scrollVelocity = 0; }
        if (this.scrollY > maxScroll) { this.scrollY = maxScroll; if (this.scrollVelocity > 0) this.scrollVelocity = 0; }

        int canvasMouseY = (int) (mouseY + this.scrollY);
        for (PanelState p : this.panels.values()) {
            if (p.dragging) { p.x = mouseX - p.dragOffsetX; p.y = canvasMouseY - p.dragOffsetY; }
            int px = p.x;
            int py = (int) Math.round(p.y - this.scrollY);
            int radius = UiStyle.cornerRadius();
            UiDraw.outlineRounded(g, px, py, PANEL_W, p.height, radius, UiStyle.withAlpha(UiStyle.primary(), 190));
            String title = p.category.getName() + (p.collapsed ? " [+]" : " [-]");
            g.drawString(MC.font, title, px + 4, py + 3, UiStyle.primary(), true);

            if (p.height > HEADER_H) {
                g.enableScissor(px, py + HEADER_H, px + PANEL_W, py + p.height);
                int rowY = py + HEADER_H;
                for (Feature f : this.normalFeatures(p.category)) rowY = this.renderRow(g, px, rowY, f, p);
                if (p.category == FeatureCategory.CLIENT) {
                    g.drawString(MC.font, "HUD" + (p.hudCollapsed ? " [+]" : " [-]"), px + 5, rowY + 2, UiStyle.text(), true);
                    rowY += HUD_HEADER_H;
                    if (p.hudOpen > 0.01F) {
                        for (Feature f : this.hudFeatures(p.category)) rowY = this.renderRow(g, px, rowY, f, p);
                    }
                }
                g.disableScissor();
            }
        }
    }

    private boolean handleFeatureClick(Feature f, PanelState p, double mx, double my, int rowY, int button, int px) {
        if (my >= rowY && my < rowY + ROW_H) {
            if (button == 0) f.toggle();
            else if (button == 1) {
                if (p.expanded == f) p.closing = !p.closing;
                else { p.expanded = f; p.expansion = 0.0F; p.closing = false; }
            }
            return true;
        }
        rowY += ROW_H;
        if (f == p.expanded && p.expansion > 0.25F) {
            int visibleH = Math.round(this.fullOptionsHeight(f) * p.expansion);
            if (my >= rowY && my < rowY + visibleH) {
                for (Option<?> o : f.getOptions()) {
                    if (!o.isVisible()) continue;
                    if (my >= rowY && my < rowY + OPTION_H) {
                        if (o instanceof HotkeyOption h) { this.bindingOption = h; this.bindingFeature = null; }
                        else if (o instanceof RangeOption r) {
                            this.draggingRange = r;
                            this.dragRangeX = px + 4;
                            this.dragRangeWidth = PANEL_W - 8;
                            this.applyRange(mx, r);
                        } else this.clickOption(o, button);
                        return true;
                    }
                    rowY += OPTION_H;
                }
                if (my >= rowY && my < rowY + OPTION_H) { this.bindingFeature = f; this.bindingOption = null; return true; }
            }
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.bindingFeature != null || this.bindingOption != null) return true;
        double mx = event.x();
        double my = event.y() + this.scrollY;
        int button = event.button();
        List<PanelState> list = new ArrayList<>(this.panels.values());
        for (PanelState p : list) p.height = this.computeHeight(p);
        for (int i = list.size() - 1; i >= 0; i--) {
            PanelState p = list.get(i);
            if (mx < p.x || mx > p.x + PANEL_W || my < p.y || my > p.y + p.height) continue;
            if (my <= p.y + HEADER_H) {
                if (button == 0) { p.dragging = true; p.dragOffsetX = (int) (mx - p.x); p.dragOffsetY = (int) (my - p.y); }
                else if (button == 1) p.collapsed = !p.collapsed;
                return true;
            }
            if (p.open < 0.5F) continue;
            int rowY = p.y + HEADER_H;
            for (Feature f : this.normalFeatures(p.category)) {
                if (this.handleFeatureClick(f, p, mx, my, rowY, button, p.x)) return true;
                rowY += this.blockHeight(f, p);
            }
            if (p.category == FeatureCategory.CLIENT) {
                if (my >= rowY && my < rowY + HUD_HEADER_H) { p.hudCollapsed = !p.hudCollapsed; return true; }
                rowY += HUD_HEADER_H;
                if (p.hudOpen > 0.5F) {
                    for (Feature f : this.hudFeatures(p.category)) {
                        if (this.handleFeatureClick(f, p, mx, my, rowY, button, p.x)) return true;
                        rowY += this.blockHeight(f, p);
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void clickOption(Option<?> o, int button) {
        if (o instanceof ActionOption a) {
            if (ClientServices.configManager != null) ClientServices.configManager.save();
            a.run();
            return;
        }
        if (o instanceof BoolOption b) b.toggle();
        else if (o instanceof ChoiceOption<?> c) { if (button == 0) c.next(); else c.previous(); }
        else if (o instanceof ColorOption c) c.cycle(button == 0);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        for (PanelState p : this.panels.values()) p.dragging = false;
        this.draggingRange = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollVelocity -= verticalAmount * 260.0;
        double maxVel = 3200.0;
        this.scrollVelocity = Math.max(-maxVel, Math.min(maxVel, this.scrollVelocity));
        return true;
    }

    private boolean matchesGuiKey(int code) {
        KeybindsFeature kb = ClientServices.keybindsFeature;
        if (kb == null) return code == GLFW.GLFW_KEY_RIGHT_SHIFT;
        Hotkey h = kb.guiKeyOption.getValue();
        return h != null && !h.isUnbound() && !h.mouse() && h.code() == code;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.bindingOption != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) { this.bindingOption = null; return true; }
            this.bindingOption.setValue(Hotkey.toggle(event.key(), false));
            this.bindingOption = null;
            return true;
        }
        if (this.bindingFeature != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) { this.bindingFeature = null; return true; }
            this.bindingFeature.setHotkey(new Hotkey(event.key(), Hotkey.Mode.TOGGLE, false));
            this.bindingFeature = null;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || this.matchesGuiKey(event.key())) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (ClientServices.configManager != null) ClientServices.configManager.save();
        super.onClose();
    }

    private static final class PanelState {
        final FeatureCategory category;
        int x;
        int y;
        int height = HEADER_H;
        boolean collapsed;
        boolean hudCollapsed;
        float open = 1.0F;
        float hudOpen = 1.0F;
        Feature expanded;
        float expansion;
        boolean closing;
        boolean dragging;
        int dragOffsetX;
        int dragOffsetY;

        PanelState(FeatureCategory category, int x, int y) {
            this.category = category;
            this.x = x;
            this.y = y;
        }
    }
}