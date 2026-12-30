package dev.kyloware.mixin;

import dev.kyloware.client.ClientServices;
import dev.kyloware.client.GameAccess;
import dev.kyloware.feature.Hotkey;
import dev.kyloware.features.client.KeybindsFeature;
import dev.kyloware.signals.KeyPressSignal;
import dev.kyloware.ui.screens.ControlScreen;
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
        if (action != 1) return;
        if (GameAccess.MC.screen != null) return;
        KeybindsFeature kb = ClientServices.keybindsFeature;
        Hotkey guiKey = kb == null ? Hotkey.toggle(GLFW.GLFW_KEY_RIGHT_SHIFT, false) : kb.guiKeyOption.getValue();
        if (guiKey != null && !guiKey.isUnbound() && !guiKey.mouse() && guiKey.code() == keyEvent.key()) {
            GameAccess.MC.setScreen(new ControlScreen());
            ci.cancel();
            return;
        }
        if (keyEvent.key() >= 0) {
            GameAccess.SIGNALS.dispatch(new KeyPressSignal(keyEvent.key(), false));
        }
    }
}