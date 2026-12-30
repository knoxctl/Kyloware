package dev.kyloware.features.combat;

import dev.kyloware.client.LabeledEntry;

public enum HelmetChoice implements LabeledEntry {
    BEST("Best"),
    TURTLE("Turtle"),
    GOLD("Gold");

    private final String displayName;

    HelmetChoice(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getName() {
        return this.displayName;
    }

    @Override
    public String toString() {
        return this.displayName;
    }
}