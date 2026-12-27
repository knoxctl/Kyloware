package dev.kyloware.feature;

import dev.kyloware.client.LabeledEntry;

public enum FeatureCategory implements LabeledEntry {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player"),
    EXPLOIT("Exploit"),
    MISC("Misc"),
    CLIENT("Client"),
    HUD("HUD");

    private final String displayName;

    FeatureCategory(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getName() {
        return this.displayName;
    }
}