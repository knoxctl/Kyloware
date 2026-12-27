package dev.kyloware.ui.screens;

import dev.kyloware.KyloWare;
import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.Hotkey;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.option.Option;
import dev.kyloware.option.RangeOption;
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
    private static final int HEADER_H = 16;
    private static final int ROW_H = 14;
    private static final int OPTION_H = 12;
    private static final int PANEL_GAP = 4;

    private final Map<FeatureCategory, PanelState> panels = new LinkedHashMap<>();
    private double scrollY;
    private Feature bindingFeature;

    public ControlScreen() {
        super(Component.literal(KyloWare.NAME));
        int x = 10;
        for (FeatureCategory category : FeatureCategory.values()) {
            this.panels.put(category, new PanelState(category, x, 10));
            x += PANEL_W + PANEL_GAP;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private List<Feature> features(FeatureCategory category) {
        if (ClientServices.featureRegistry == null) {
            return List.of();
        }
        return ClientServices.featureRegistry.getByCategory(category);
    }

    private int computeHeight(PanelState state) {
        int h = HEADER_H;
        for (Feature feature : this.features(state.category)) {
            h += ROW_H;
            if (feature == state.expanded) {
                for (Option<?> option : feature.getOptions()) {
                    if (option.isVisible()) {
                        h += OPTION_H;
                    }
                }
                h += OPTION_H;
            }
        }
        return h;
    }

    private String trim(String text, int maxWidth) {
        if (MC.font.width(text) <= maxWidth) {
            return text;
        }
        String s = text;
        while (s.length() > 3 && MC.font.width(s + "...") > maxWidth) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "...";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        int canvasMouseY = (int) (mouseY + this.scrollY);
        int maxBottom = 0;
        for (PanelState panel : this.panels.values()) {
            if (panel.dragging) {
                panel.x = mouseX - panel.dragOffsetX;
                panel.y = canvasMouseY - panel.dragOffsetY;
            }
            panel.height = this.computeHeight(panel);
            maxBottom = Math.max(maxBottom, panel.y + panel.height + 10);
        }
        double maxScroll = Math.max(0, maxBottom - (this.height - 10));
        if (this.scrollY > maxScroll) {
            this.scrollY = maxScroll;
        }
        if (this.scrollY < 0) {
            this.scrollY = 0;
        }

        for (PanelState panel : this.panels.values()) {
            int px = panel.x;
            int py = (int) (panel.y - this.scrollY);
            graphics.fill(px, py, px + PANEL_W, py + panel.height, 0xE0161616);
            graphics.fill(px, py, px + PANEL_W, py + HEADER_H, 0xFF2A2A2A);
            graphics.drawString(MC.font, panel.category.getName(), px + 4, py + 4, 0xFFFFFFFF, true);
            int rowY = py + HEADER_H;
            for (Feature feature : this.features(panel.category)) {
                int rowColor = feature.isToggled() ? 0xCC3A7D44 : 0xCC242424;
                graphics.fill(px + 1, rowY, px + PANEL_W - 1, rowY + ROW_H - 1, rowColor);
                String label = feature.getName();
                if (feature.getInfo() != null) {
                    label = label + " [" + feature.getInfo() + "]";
                }
                graphics.drawString(MC.font, this.trim(label, PANEL_W - 8), px + 4, rowY + 3, 0xFFFFFFFF, true);
                rowY += ROW_H;
                if (feature == panel.expanded) {
                    for (Option<?> option : feature.getOptions()) {
                        if (!option.isVisible()) {
                            continue;
                        }
                        graphics.fill(px + 4, rowY, px + PANEL_W - 2, rowY + OPTION_H - 1, 0xCC1C1C1C);
                        String text = option.getName() + ": " + option.getValue();
                        graphics.drawString(MC.font, this.trim(text, PANEL_W - 10), px + 6, rowY + 2, 0xFFCCCCCC, true);
                        rowY += OPTION_H;
                    }
                    graphics.fill(px + 4, rowY, px + PANEL_W - 2, rowY + OPTION_H - 1, 0xCC2B2B2B);
                    String bind = "Bind: " + (feature.getHotkey().isUnbound() ? "None" : feature.getHotkey().getDisplayName());
                    graphics.drawString(MC.font, this.trim(bind, PANEL_W - 10), px + 6, rowY + 2, 0xFFFFAA00, true);
                    rowY += OPTION_H;
                }
            }
        }
        String footer;
        if (this.bindingFeature != null) {
            footer = "Press key for " + this.bindingFeature.getName() + " | ESC: cancel";
        } else {
            footer = KyloWare.NAME + " v" + KyloWare.VERSION + " | Wheel: scroll screen | Drag header | RMB: options | LMB: toggle/bind | RS/ESC: close";
        }
        graphics.drawString(MC.font, footer, 10, this.height - 12, 0xFFAAAAAA, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.bindingFeature != null) {
            return true;
        }
        double mx = event.x();
        double my = event.y() + this.scrollY;
        int button = event.button();
        List<PanelState> list = new ArrayList<>(this.panels.values());
        for (PanelState panel : list) {
            panel.height = this.computeHeight(panel);
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            PanelState panel = list.get(i);
            if (mx < panel.x || mx > panel.x + PANEL_W) {
                continue;
            }
            if (my < panel.y || my > panel.y + panel.height) {
                continue;
            }
            if (my <= panel.y + HEADER_H && button == 0) {
                panel.dragging = true;
                panel.dragOffsetX = (int) (mx - panel.x);
                panel.dragOffsetY = (int) (my - panel.y);
                return true;
            }
            int rowY = panel.y + HEADER_H;
            for (Feature feature : this.features(panel.category)) {
                if (my >= rowY && my < rowY + ROW_H) {
                    if (button == 0) {
                        feature.toggle();
                    } else if (button == 1) {
                        panel.expanded = panel.expanded == feature ? null : feature;
                    }
                    return true;
                }
                rowY += ROW_H;
                if (feature == panel.expanded) {
                    for (Option<?> option : feature.getOptions()) {
                        if (!option.isVisible()) {
                            continue;
                        }
                        if (my >= rowY && my < rowY + OPTION_H) {
                            this.clickOption(option, button);
                            return true;
                        }
                        rowY += OPTION_H;
                    }
                    if (my >= rowY && my < rowY + OPTION_H) {
                        this.bindingFeature = feature;
                        return true;
                    }
                    rowY += OPTION_H;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void clickOption(Option<?> option, int button) {
        if (option instanceof BoolOption boolOption) {
            boolOption.toggle();
        } else if (option instanceof ChoiceOption<?> choiceOption) {
            if (button == 0) {
                choiceOption.next();
            } else {
                choiceOption.previous();
            }
        } else if (option instanceof RangeOption rangeOption) {
            double delta = rangeOption.getStep() * (button == 0 ? 1.0 : -1.0);
            rangeOption.setValue(rangeOption.getValue() + delta);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        for (PanelState panel : this.panels.values()) {
            panel.dragging = false;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollY -= verticalAmount * 20.0;
        if (this.scrollY < 0) {
            this.scrollY = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.bindingFeature != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                this.bindingFeature = null;
                return true;
            }
            this.bindingFeature.setHotkey(new Hotkey(event.key(), Hotkey.Mode.TOGGLE, false));
            this.bindingFeature = null;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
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

    private static final class PanelState {
        final FeatureCategory category;
        int x;
        int y;
        int height = HEADER_H;
        Feature expanded;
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