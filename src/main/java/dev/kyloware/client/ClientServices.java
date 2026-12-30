package dev.kyloware.client;

import dev.kyloware.config.ConfigManager;
import dev.kyloware.features.client.CapesFeature;
import dev.kyloware.features.client.ColorsFeature;
import dev.kyloware.features.client.KeybindsFeature;
import dev.kyloware.features.client.NotificationsFeature;
import dev.kyloware.features.client.UiFeature;
import dev.kyloware.features.render.AllVisionFeature;
import dev.kyloware.features.render.BlurFeature;
import dev.kyloware.registry.FeatureRegistry;
import dev.kyloware.signal.SignalBus;

public final class ClientServices {
    public static FeatureRegistry featureRegistry;
    public static ConfigManager configManager;
    public static UiFeature uiFeature;
    public static KeybindsFeature keybindsFeature;
    public static CapesFeature capesFeature;
    public static ColorsFeature colorsFeature;
    public static NotificationsFeature notificationsFeature;
    public static AllVisionFeature allVisionFeature;
    public static BlurFeature blurFeature;

    private ClientServices() {
    }

    public static SignalBus signals() {
        return GameAccess.SIGNALS;
    }
}