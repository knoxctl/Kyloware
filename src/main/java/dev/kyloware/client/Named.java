package dev.kyloware.client;

import java.util.Objects;

public class Named implements LabeledEntry {
    private final String name;
    private String description = "";

    public Named(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean hasDescription() {
        return !this.description.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        Named named = (Named) other;
        return Objects.equals(this.name, named.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name);
    }
}