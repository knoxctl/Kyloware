package dev.kyloware.feature;

import dev.kyloware.client.LabeledEntry;
import dev.kyloware.util.KeyUtils;

public record Hotkey(int code, Mode mode, boolean mouse) {
    public static final Hotkey UNBOUND = new Hotkey(-1, Mode.TOGGLE, false);

    public boolean isUnbound() {
        return this.code < 0;
    }

    public static Hotkey toggle(int code, boolean mouse) {
        return new Hotkey(code, Mode.TOGGLE, mouse);
    }

    public Hotkey withMode(Mode mode) {
        return new Hotkey(this.code, mode, this.mouse);
    }

    public Hotkey withCode(int code) {
        return new Hotkey(code, this.mode, this.mouse);
    }

    public Hotkey withMouse(boolean mouse) {
        return new Hotkey(this.code, this.mode, mouse);
    }

    public String getDisplayName() {
        return KeyUtils.getKeyName(this);
    }

    public enum Mode implements LabeledEntry {
        TOGGLE("Toggle", "toggle"),
        HOLD("Hold", "hold"),
        HOLD_REVERSE("ReverseHold", "hold_reverse");

        private final String displayName;
        private final String serializedName;

        Mode(String displayName, String serializedName) {
            this.displayName = displayName;
            this.serializedName = serializedName;
        }

        @Override
        public String getName() {
            return this.displayName;
        }

        public String getSerializedName() {
            return this.serializedName;
        }

        public static Mode fromSerializedName(String value) {
            if (value == null) {
                return TOGGLE;
            }
            return switch (value.trim().toLowerCase()) {
                case "hold" -> HOLD;
                case "hold_reverse" -> HOLD_REVERSE;
                default -> TOGGLE;
            };
        }
    }
}