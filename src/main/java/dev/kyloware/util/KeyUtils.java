package dev.kyloware.util;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.kyloware.feature.Hotkey;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class KeyUtils {
    private KeyUtils() {
    }

    public static String getKeyName(Hotkey hotkey) {
        if (hotkey == null || hotkey.isUnbound()) {
            return "None";
        }
        try {
            InputConstants.Key key = hotkey.mouse()
                    ? InputConstants.Type.MOUSE.getOrCreate(hotkey.code())
                    : InputConstants.Type.KEYSYM.getOrCreate(hotkey.code());
            return key.getDisplayName().getString();
        } catch (Exception e) {
            return "Key " + hotkey.code();
        }
    }

    public static boolean isPhysicallyDown(Hotkey hotkey) {
        if (hotkey == null || hotkey.isUnbound()) {
            return false;
        }
        Window window = Minecraft.getInstance().getWindow();
        if (hotkey.mouse()) {
            return GLFW.glfwGetMouseButton(window.handle(), hotkey.code()) == GLFW.GLFW_PRESS;
        }
        return InputConstants.isKeyDown(window, hotkey.code());
    }
}