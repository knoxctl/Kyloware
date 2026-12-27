package dev.kyloware.client;

import dev.kyloware.registry.FeatureRegistry;
import dev.kyloware.signal.SignalBus;

public final class ClientServices {
    public static FeatureRegistry featureRegistry;

    private ClientServices() {
    }

    public static SignalBus signals() {
        return GameAccess.SIGNALS;
    }
}