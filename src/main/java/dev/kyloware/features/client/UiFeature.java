package dev.kyloware.features.client;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.ActionOption;
import dev.kyloware.option.BoolOption;
import dev.kyloware.option.ColorOption;
import dev.kyloware.option.RangeOption;
import dev.kyloware.ui.screens.HudEditorScreen;

public class UiFeature extends Feature {
    public final ColorOption primaryOption;
    public final ColorOption secondaryOption;
    public final ColorOption backgroundColorOption;
    public final ColorOption textColorOption;
    public final RangeOption backgroundOpacityOption;
    public final RangeOption moduleTransparencyOption;
    public final RangeOption cornerRadiusOption;
    public final BoolOption blurOption;
    public final ActionOption hudEditorOption;

    public UiFeature() {
        super("Interface", "Client interface appearance.", FeatureCategory.CLIENT);
        this.primaryOption = this.add(new ColorOption("Primary", 0xFF6EC8FF));
        this.secondaryOption = this.add(new ColorOption("Secondary", 0xFF2B7BB9));
        this.backgroundColorOption = this.add(new ColorOption("Background", 0xFF0E1A26));
        this.textColorOption = this.add(new ColorOption("TextColor", 0xFFFFFFFF));
        this.backgroundOpacityOption = this.add(new RangeOption("BackgroundOpacity", 0.30, 0.0, 1.0, 0.05));
        this.moduleTransparencyOption = this.add(new RangeOption("ModuleTransparency", 0.20, 0.0, 0.85, 0.05));
        this.cornerRadiusOption = this.add(new RangeOption("CornerRadius", 4.0, 0.0, 8.0, 1.0));
        this.blurOption = this.add(new BoolOption("Blur", true));
        this.hudEditorOption = this.add(new ActionOption("HudEditor", () -> {
            if (MC.screen == null) MC.setScreen(new HudEditorScreen());
        }));
        this.setDrawn(false);
    }

    @Override
    public boolean isToggled() {
        return true;
    }

    @Override
    public void disable() {
    }
}