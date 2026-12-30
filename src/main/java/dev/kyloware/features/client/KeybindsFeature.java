package dev.kyloware.features.client;

import dev.kyloware.feature.Feature;
import dev.kyloware.feature.FeatureCategory;
import dev.kyloware.feature.Hotkey;
import dev.kyloware.option.HotkeyOption;
import org.lwjgl.glfw.GLFW;

public class KeybindsFeature extends Feature {
    public final HotkeyOption guiKeyOption;

    public KeybindsFeature() {
        super("Keybinds", "Client keybinds.", FeatureCategory.CLIENT);
        this.guiKeyOption = this.add(new HotkeyOption("GuiKey", Hotkey.toggle(GLFW.GLFW_KEY_RIGHT_SHIFT, false)));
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