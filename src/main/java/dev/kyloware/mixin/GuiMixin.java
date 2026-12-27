package dev.kyloware.mixin;

import dev.kyloware.client.GameAccess;
import dev.kyloware.signals.HudDrawSignal;
import dev.kyloware.ui.screens.ControlScreen;
import dev.kyloware.ui.screens.HudEditorScreen;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void kyloware$render(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (GameAccess.MC.screen instanceof ControlScreen || GameAccess.MC.screen instanceof HudEditorScreen) {
            return;
        }
        GameAccess.SIGNALS.dispatch(new HudDrawSignal(graphics));
    }
}