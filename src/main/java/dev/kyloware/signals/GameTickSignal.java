package dev.kyloware.signals;

import dev.kyloware.signal.Phase;

public class GameTickSignal {
    private final Phase phase;

    public GameTickSignal(Phase phase) {
        this.phase = phase;
    }

    public Phase getPhase() {
        return this.phase;
    }
}