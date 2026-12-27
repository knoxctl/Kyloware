package dev.kyloware.registry;

import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.Hotkey;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.GameTickSignal;
import dev.kyloware.signals.KeyPressSignal;
import dev.kyloware.util.KeyUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FeatureRegistry implements GameAccess {
    private final List<Feature> features = new ArrayList<>();

    public FeatureRegistry() {
        SIGNALS.register(this);
    }

    public boolean register(Feature feature) {
        if (this.features.contains(feature)) {
            return false;
        }
        this.features.add(feature);
        this.features.sort(Comparator.comparing(Feature::getName));
        return true;
    }

    public boolean unregister(Feature feature) {
        return this.features.remove(feature);
    }

    public List<Feature> getAll() {
        return this.features;
    }

    public List<Feature> getByCategory(FeatureCategory category) {
        return this.features.stream().filter(f -> f.getCategory() == category).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public <T extends Feature> T get(Class<T> type) {
        for (Feature feature : this.features) {
            if (type.isInstance(feature)) {
                return type.cast(feature);
            }
        }
        return null;
    }

    public Feature getByName(String name) {
        for (Feature feature : this.features) {
            if (feature.getName().equalsIgnoreCase(name)) {
                return feature;
            }
        }
        return null;
    }

    @Subscribe
    private void onKeyPress(KeyPressSignal signal) {
        if (KeyUtils.isPhysicallyDown(new Hotkey(292, Hotkey.Mode.TOGGLE, false))) {
            return;
        }
        for (Feature feature : this.features) {
            Hotkey hotkey = feature.getHotkey();
            if (hotkey.isUnbound()) {
                continue;
            }
            if (hotkey.mouse() != signal.isMouse() || hotkey.code() != signal.getCode()) {
                continue;
            }
            if (hotkey.mode() == Hotkey.Mode.TOGGLE) {
                feature.toggle();
            }
        }
    }

    @Subscribe(priority = -200)
    private void onTick(GameTickSignal signal) {
        if (!signal.getPhase().isPre()) {
            return;
        }
        for (Feature feature : this.features) {
            Hotkey hotkey = feature.getHotkey();
            if (hotkey.isUnbound() || hotkey.mode() == Hotkey.Mode.TOGGLE) {
                continue;
            }
            boolean holdMode = hotkey.mode() == Hotkey.Mode.HOLD;
            if (MC.screen != null && feature.isToggled() != holdMode) {
                continue;
            }
            boolean shouldEnable = holdMode == KeyUtils.isPhysicallyDown(hotkey);
            feature.setToggled(shouldEnable);
        }
    }
}