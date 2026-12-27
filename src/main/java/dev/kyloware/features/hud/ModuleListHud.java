package dev.kyloware.features.hud;

import dev.kyloware.client.ClientServices;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.HudElement;
import dev.kyloware.signals.HudDrawSignal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleListHud extends HudElement {
    public ModuleListHud() {
        super("ModuleList", "Displays enabled features.");
    }

    @Override
    protected void render(HudDrawSignal signal) {
        if (ClientServices.featureRegistry == null) {
            return;
        }
        GuiGraphics graphics = signal.getGraphics();
        List<Feature> active = ClientServices.featureRegistry.getAll().stream()
                .filter(feature -> feature.isToggled()
                        && feature.isDrawn()
                        && feature != this
                        && feature.getCategory() != FeatureCategory.HUD)
                .sorted(Comparator.comparingInt(feature -> -MC.font.width(feature.getName())))
                .collect(Collectors.toList());
        int y = 6;
        int screenWidth = graphics.guiWidth();
        for (Feature feature : active) {
            String name = feature.getName();
            int width = MC.font.width(name) + 6;
            int x = screenWidth - width - 4;
            graphics.fill(x, y, x + width, y + 10, 0x55000000);
            graphics.drawString(MC.font, Component.literal(name), x + 3, y + 1, 0xFFFFFFFF, true);
            y += 11;
        }
    }
}