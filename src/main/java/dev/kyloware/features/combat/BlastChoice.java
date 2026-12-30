package dev.kyloware.features.combat;

import dev.kyloware.client.LabeledEntry;

public enum BlastChoice implements LabeledEntry {
    NONE("None"),
    ALL("All"),
    LEGS("Legs"),
    SMART("Smart");

    private final String displayName;

    BlastChoice(String displayName) {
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