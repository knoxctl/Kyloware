package dev.kyloware.features.render;

import dev.kyloware.access.OptionValueAccess;
import dev.kyloware.client.LabeledEntry;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.option.ChoiceOption;
import dev.kyloware.option.RangeOption;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.GameTickSignal;
import net.minecraft.client.OptionInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class AllVisionFeature extends Feature {
    public enum BrightnessChoice implements LabeledEntry {
        GAMMA("Gamma"),
        POTION("Potion"),
        NONE("None");

        private final String displayName;

        BrightnessChoice(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String getName() {
            return this.displayName;
        }

        @Override
        public String toString() {
            return this.displayName;
        }
    }

    public final ChoiceOption<BrightnessChoice> brightnessOption;
    public final RangeOption gammaOption;
    private double savedGamma = 1.0;

    public AllVisionFeature() {
        super("AllVision", "Boosts world brightness.", FeatureCategory.RENDER);
        this.brightnessOption = this.add(new ChoiceOption<>("Brightness", BrightnessChoice.GAMMA));
        this.gammaOption = this.add(new RangeOption("Gamma", 10.0, 1.0, 16.0, 0.5));
        this.gammaOption.addVisibilityPredicate(v -> this.brightnessOption.getValue() == BrightnessChoice.GAMMA);
    }

    @Override
    public void onEnable() {
        this.savedGamma = MC.options.gamma().get();
        this.apply();
    }

    @Override
    public void onDisable() {
        this.restoreGamma();
        this.clearPotion();
    }

    @Subscribe
    private void onTick(GameTickSignal signal) {
        if (signal.getPhase().isPre() && this.isToggled()) {
            this.apply();
        }
    }

    private void apply() {
        if (this.brightnessOption.getValue() == BrightnessChoice.GAMMA) {
            this.forceGamma(this.gammaOption.getValue());
            this.clearPotion();
        } else if (this.brightnessOption.getValue() == BrightnessChoice.POTION) {
            this.restoreGamma();
            this.applyPotion();
        } else {
            this.restoreGamma();
            this.clearPotion();
        }
    }

    private void forceGamma(double value) {
        OptionInstance<Double> gamma = MC.options.gamma();
        Object raw = gamma;
        if (raw instanceof OptionValueAccess access) {
            access.forceSetValue(value);
        }
    }

    private void restoreGamma() {
        this.forceGamma(this.savedGamma);
    }

    private void applyPotion() {
        if (MC.player != null && !MC.player.hasEffect(MobEffects.NIGHT_VISION)) {
            MC.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 68, false, false));
        }
    }

    private void clearPotion() {
        if (MC.player != null) {
            MobEffectInstance effect = MC.player.getEffect(MobEffects.NIGHT_VISION);
            if (effect != null && effect.getAmplifier() == 68) {
                MC.player.removeEffect(MobEffects.NIGHT_VISION);
            }
        }
    }
}