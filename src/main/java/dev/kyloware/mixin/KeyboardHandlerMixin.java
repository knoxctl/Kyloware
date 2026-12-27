package dev.kyloware.mixin;

import dev.kyloware.client.GameAccess;
import dev.kyloware.signals.KeyPressSignal;
import dev.kyloware.ui.screens.ControlScreen;
import dev.kyloware.ui.screens.HudEditorScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void kyloware$keyPress(long windowHandle, int action, KeyEvent keyEvent, CallbackInfo ci) {
        if (action == 1 && keyEvent.key() == GLFW.GLFW_KEY_RIGHT_SHIFT && GameAccess.MC.screen == null) {
            GameAccess.MC.setScreen(new ControlScreen());
            ci.cancel();
            return;
        }
        if (action == 1 && keyEvent.key() == GLFW.GLFW_KEY_RIGHT_ALT && GameAccess.MC.screen == null) {
            GameAccess.MC.setScreen(new HudEditorScreen());
            ci.cancel();
            return;
        }
        if (action == 1 && keyEvent.key() >= 0 && GameAccess.MC.screen == null) {
            GameAccess.SIGNALS.dispatch(new KeyPressSignal(keyEvent.key(), false));
        }
    }
}