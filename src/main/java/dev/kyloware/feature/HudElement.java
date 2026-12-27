package dev.kyloware.feature;

import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.HudDrawSignal;

public abstract class HudElement extends Feature {
    protected HudElement(String name, String description) {
        super(name, description, FeatureCategory.HUD);
    }

    @Subscribe
    private void onHudDraw(HudDrawSignal signal) {
        if (this.isToggled()) {
            this.render(signal);
        }
    }

    protected abstract void render(HudDrawSignal signal);
}