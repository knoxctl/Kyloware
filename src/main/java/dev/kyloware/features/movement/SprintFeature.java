package dev.kyloware.features.movement;

import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.signal.Subscribe;
import dev.kyloware.signals.GameTickSignal;
import net.minecraft.client.player.LocalPlayer;

public class SprintFeature extends Feature {
    public SprintFeature() {
        super("Sprint", "Sprints automatically.", FeatureCategory.MOVEMENT);
    }

    @Subscribe
    private void onTick(GameTickSignal signal) {
        if (!signal.getPhase().isPre()) {
            return;
        }
        LocalPlayer player = GameAccess.MC.player;
        if (player == null || GameAccess.MC.level == null) {
            return;
        }
        if (player.isShiftKeyDown()) {
            return;
        }
        if (player.getAbilities().flying) {
            return;
        }
        if (player.isInWater() || player.isInLava()) {
            return;
        }
        if (player.isVisuallySwimming()) {
            return;
        }
        if (!player.input.hasForwardImpulse()) {
            return;
        }
        player.setSprinting(true);
    }

    @Override
    public void onDisable() {
        LocalPlayer player = GameAccess.MC.player;
        if (player != null) {
            player.setSprinting(false);
        }
    }
}