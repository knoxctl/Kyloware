package dev.kyloware.features.client;

import dev.kyloware.client.ClientServices;
import dev.kyloware.client.LabeledEntry;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.ChoiceOption;

public class ColorsFeature extends Feature {
    public final ChoiceOption<Theme> themeOption;

    public ColorsFeature() {
        super("Colors", "Interface color themes.", FeatureCategory.CLIENT);
        this.themeOption = this.add(new ChoiceOption<>("Theme", Theme.SKY));
        this.themeOption.setChangeCallback(this::applyTheme);
        this.setDrawn(false);
    }

    @Override
    public boolean isToggled() {
        return true;
    }

    @Override
    public void onEnable() {
        this.applyTheme();
    }

    public void applyTheme() {
        if (ClientServices.uiFeature == null) {
            return;
        }
        Theme theme = this.themeOption.getValue();
        ClientServices.uiFeature.primaryOption.setValue(theme.primary);
        ClientServices.uiFeature.secondaryOption.setValue(theme.secondary);
        ClientServices.uiFeature.backgroundColorOption.setValue(theme.background);
    }

    @Override
    public void disable() {
    }

    public enum Theme implements LabeledEntry {
        SKY("Sky", 0xFF6EC8FF, 0xFF2B7BB9, 0xFF0E1A26),
        OCEAN("Ocean", 0xFF4FD1C5, 0xFF286F8B, 0xFF0B1721),
        MINT("Mint", 0xFF8FF0C0, 0xFF3B8F6E, 0xFF10201A),
        SUNSET("Sunset", 0xFFFF9A6C, 0xFFB5545A, 0xFF1F1218),
        MONO("Mono", 0xFFE5E7EB, 0xFF52525B, 0xFF18181B);

        private final String displayName;
        final int primary;
        final int secondary;
        final int background;

        Theme(String displayName, int primary, int secondary, int background) {
            this.displayName = displayName;
            this.primary = primary;
            this.secondary = secondary;
            this.background = background;
        }

        @Override
        public String getName() {
            return this.displayName;
        }
    }
}