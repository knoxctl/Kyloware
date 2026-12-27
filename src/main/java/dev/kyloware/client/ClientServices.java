package dev.kyloware.client;

import dev.kyloware.signal.SignalBus;

public final class ClientServices {
    private ClientServices() {
    }

    public static SignalBus signals() {
        return GameAccess.SIGNALS;
    }
}