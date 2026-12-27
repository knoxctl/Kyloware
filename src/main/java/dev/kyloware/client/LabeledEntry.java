package dev.kyloware.client;

import net.minecraft.network.chat.Component;

public interface LabeledEntry {
    String getName();

    default LabeledEntry withName(String name) {
        return () -> name;
    }

    default Component getDisplayComponent() {
        return Component.literal(getName());
    }
}