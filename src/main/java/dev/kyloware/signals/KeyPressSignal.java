package dev.kyloware.signals;

public class KeyPressSignal {
    private final int code;
    private final boolean mouse;

    public KeyPressSignal(int code, boolean mouse) {
        this.code = code;
        this.mouse = mouse;
    }

    public int getCode() {
        return this.code;
    }

    public boolean isMouse() {
        return this.mouse;
    }
}