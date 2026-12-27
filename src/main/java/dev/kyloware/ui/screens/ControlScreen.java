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

import java.util.Arrays;
import java.util.List;

public class ControlScreen extends Screen implements GameAccess {
    private static final int SIDEBAR_X = 16;
    private static final int SIDEBAR_Y = 16;
    private static final int SIDEBAR_W = 96;
    private static final int ROW_H = 16;
    private static final int CONTENT_X = SIDEBAR_X + SIDEBAR_W + 14;
    private static final int CONTENT_Y = 16;
    private static final int CONTENT_W = 230;

    private FeatureCategory selectedCategory = FeatureCategory.MOVEMENT;
    private Feature expandedFeature;
    private Feature bindingFeature;
    private double scrollOffset;

    public ControlScreen() {
        super(Component.literal(KyloWare.NAME));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        List<FeatureCategory> categories = Arrays.asList(FeatureCategory.values());
        graphics.fill(SIDEBAR_X - 4, SIDEBAR_Y - 4, SIDEBAR_X + SIDEBAR_W + 4, SIDEBAR_Y + categories.size() * ROW_H + 8, 0xDD161616);

        int catY = SIDEBAR_Y;
        for (FeatureCategory category : categories) {
            boolean selected = category == this.selectedCategory;
            if (selected) {
                graphics.fill(SIDEBAR_X, catY, SIDEBAR_X + SIDEBAR_W, catY + ROW_H - 2, 0xCC3A3A3A);
            }
            int color = selected ? 0xFFFFFFFF : 0xFFAAAAAA;
            graphics.drawString(MC.font, category.getName(), SIDEBAR_X + 4, catY + 4, color, true);
            catY += ROW_H;
        }

        graphics.fill(CONTENT_X - 4, CONTENT_Y - 4, CONTENT_X + CONTENT_W + 4, this.height - 12, 0xDD161616);

        List<Feature> features = ClientServices.featureRegistry == null
                ? List.of()
                : ClientServices.featureRegistry.getByCategory(this.selectedCategory);

        graphics.enableScissor(CONTENT_X, CONTENT_Y, CONTENT_X + CONTENT_W, this.height - 16);
        int y = CONTENT_Y - (int) this.scrollOffset;

        for (Feature feature : features) {
            int rowColor = feature.isToggled() ? 0xCC2E7D32 : 0xCC2A2A2A;
            graphics.fill(CONTENT_X, y, CONTENT_X + CONTENT_W, y + 16, rowColor);

            String label = feature.getName();
            if (feature.getInfo() != null) {
                label = label + " [" + feature.getInfo() + "]";
            }
            graphics.drawString(MC.font, label, CONTENT_X + 4, y + 4, 0xFFFFFFFF, true);

            if (feature == this.expandedFeature) {
                int optY = y + 16;
                for (Option<?> option : feature.getOptions()) {
                    if (!option.isVisible()) {
                        continue;
                    }
                    graphics.fill(CONTENT_X + 8, optY, CONTENT_X + CONTENT_W, optY + 14, 0xCC202020);
                    graphics.drawString(MC.font, option.getName() + ": " + option.getValue(), CONTENT_X + 12, optY + 3, 0xFFCCCCCC, true);
                    optY += 14;
                }
                graphics.fill(CONTENT_X + 8, optY, CONTENT_X + CONTENT_W, optY + 14, 0xCC2B2B2B);
                String bindLabel = "Bind: " + (feature.getHotkey().isUnbound() ? "None" : feature.getHotkey().getDisplayName());
                graphics.drawString(MC.font, bindLabel, CONTENT_X + 12, optY + 3, 0xFFFFAA00, true);
                y = optY + 16;
            } else {
                y += 18;
            }
        }
        graphics.disableScissor();

        String footer = KyloWare.NAME + " v" + KyloWare.VERSION + " | RMB: options | LMB bind row: set key | RS / ESC: close";
        graphics.drawString(MC.font, footer, CONTENT_X, this.height - 12, 0xFF888888, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();

        List<FeatureCategory> categories = Arrays.asList(FeatureCategory.values());
        if (mx >= SIDEBAR_X && mx <= SIDEBAR_X + SIDEBAR_W && my >= SIDEBAR_Y) {
            int index = (int) ((my - SIDEBAR_Y) / ROW_H);
            if (index >= 0 && index < categories.size()) {
                this.selectedCategory = categories.get(index);
                this.expandedFeature = null;
                this.scrollOffset = 0;
                return true;
            }
        }

        if (mx >= CONTENT_X && mx <= CONTENT_X + CONTENT_W && my >= CONTENT_Y && my <= this.height - 16) {
            List<Feature> features = ClientServices.featureRegistry == null
                    ? List.of()
                    : ClientServices.featureRegistry.getByCategory(this.selectedCategory);
            int y = CONTENT_Y - (int) this.scrollOffset;
            for (Feature feature : features) {
                if (my >= y && my < y + 16) {
                    if (button == 0) {
                        feature.toggle();
                    } else if (button == 1) {
                        this.expandedFeature = this.expandedFeature == feature ? null : feature;
                    }
                    return true;
                }
                y += 16;
                if (feature == this.expandedFeature) {
                    for (Option<?> option : feature.getOptions()) {
                        if (!option.isVisible()) {
                            continue;
                        }
                        if (my >= y && my < y + 14) {
                            this.clickOption(option, button);
                            return true;
                        }
                        y += 14;
                    }
                    if (my >= y && my < y + 14) {
                        this.bindingFeature = feature;
                        return true;
                    }
                    y += 16;
                } else {
                    y += 2;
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
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        this.scrollOffset = Math.max(0.0, this.scrollOffset - verticalAmount * 16.0);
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
}