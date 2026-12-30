package dev.kyloware.features.render;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.RangeOption;

public class BlurFeature extends Feature {
    public final RangeOption radiusOption;

    public BlurFeature() {
        super("Blur", "Blurs the background in GUIs.", FeatureCategory.RENDER);
        this.radiusOption = this.add(new RangeOption("Radius", 6.0, 1.0, 16.0, 1.0));
        this.setDrawn(false);
    }

    public int getRadius() {
        return this.radiusOption.getValue().intValue();
    }
}