package dev.kyloware.signals;

import dev.kyloware.feature.Feature;

public class FeatureToggleSignal {
    private final Feature feature;

    public FeatureToggleSignal(Feature feature) {
        this.feature = feature;
    }

    public Feature getFeature() {
        return this.feature;
    }
}