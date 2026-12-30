package dev.kyloware.features.client;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.ActionOption;
import dev.kyloware.option.BoolOption;
import dev.kyloware.ui.screens.CapeScreen;

public class CapesFeature extends Feature {
    public final ActionOption openOption;
    public final BoolOption rotatePreviewOption;

    public CapesFeature() {
        super("Capes", "Custom capes from config/kyloware/capes.", FeatureCategory.CLIENT);
        this.openOption = this.add(new ActionOption("Open Capes", () -> MC.setScreen(new CapeScreen())));
        this.rotatePreviewOption = this.add(new BoolOption("RotatePreview", true));
        this.setDrawn(false);
    }
}