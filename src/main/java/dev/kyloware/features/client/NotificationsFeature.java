package dev.kyloware.features.client;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.BoolOption;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.FeatureToggleSignal;
import dev.kyloware.signals.HudDrawSignal;
import dev.kyloware.ui.UiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationsFeature extends Feature {
    private static final List<Entry> ENTRIES = new ArrayList<>();
    public final BoolOption toggleOption;

    public NotificationsFeature() {
        super("Notifications", "Client toggle notifications.", FeatureCategory.CLIENT);
        this.toggleOption = this.add(new BoolOption("OnToggle", true));
        this.setDrawn(false);
    }

    private record Entry(String text, long createdAt) {
    }

    @Subscribe
    private void onFeatureToggle(FeatureToggleSignal signal) {
        if (!this.toggleOption.getValue() || signal.getFeature() == this) {
            return;
        }
        String prefix = signal.getFeature().isToggled() ? "+ " : "- ";
        ENTRIES.add(new Entry(prefix + signal.getFeature().getName(), System.currentTimeMillis()));
        if (ENTRIES.size() > 8) {
            ENTRIES.removeFirst();
        }
    }

    @Subscribe
    private void onHudDraw(HudDrawSignal signal) {
        if (!this.isToggled()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Entry> iterator = ENTRIES.iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (now - entry.createdAt() > 3000L) {
                iterator.remove();
            }
        }
        GuiGraphics graphics = signal.getGraphics();
        int y = graphics.guiHeight() - 20;
        for (int i = ENTRIES.size() - 1; i >= 0; i--) {
            Entry entry = ENTRIES.get(i);
            long age = now - entry.createdAt();
            int alpha = age > 2200L ? (int) Math.max(0, 255 - (age - 2200L) * 255L / 800L) : 255;
            int width = MC.font.width(entry.text()) + 10;
            int x = graphics.guiWidth() - width - 6;
            int bg = UiStyle.background(alpha * 3 / 4);
            graphics.fill(x, y, x + width, y + 12, bg);
            graphics.fill(x, y, x + 2, y + 12, UiStyle.withAlpha(UiStyle.primary(), alpha));
            graphics.drawString(MC.font, Component.literal(entry.text()), x + 5, y + 2, UiStyle.withAlpha(UiStyle.text(), alpha), true);
            y -= 14;
        }
    }
}