package dev.kyloware.features.hud;

import dev.kyloware.client.ClientServices;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ModuleListHud extends HudElement {
    public ModuleListHud() {
        super("ModuleList", "Displays enabled features.");
        this.x = 150;
        this.y = 6;
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (ClientServices.featureRegistry == null) {
            return;
        }
        GuiGraphics graphics = signal.getGraphics();
        List<Feature> active = new ArrayList<>();
        for (Feature feature : ClientServices.featureRegistry.getAll()) {
            if (feature.isToggled() && feature.isDrawn() && feature != this && feature.getCategory() != FeatureCategory.HUD) {
                active.add(feature);
            }
        }
        active.sort(Comparator.comparingInt(feature -> -MC.font.width(feature.getName())));
        int maxWidth = 40;
        for (Feature feature : active) {
            maxWidth = Math.max(maxWidth, MC.font.width(feature.getName()) + 6);
        }
        this.width = maxWidth;
        this.height = Math.max(10, active.size() * 11);
        int px = this.x;
        int py = this.y;
        int rowY = py;
        for (Feature feature : active) {
            int rowWidth = MC.font.width(feature.getName()) + 6;
            graphics.fill(px, rowY, px + rowWidth, rowY + 10, 0x55000000);
            graphics.drawString(MC.font, Component.literal(feature.getName()), px + 3, rowY + 1, 0xFFFFFFFF, true);
            rowY += 11;
        }
    }
}