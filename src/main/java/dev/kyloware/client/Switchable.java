package dev.kyloware.client;

public interface Switchable {
    void enable();

    boolean isToggled();

    void disable();

    default void toggle() {
        if (this.isToggled()) {
            this.disable();
        } else {
            this.enable();
        }
    }

    default void setToggled(boolean state) {
        if (this.isToggled() != state) {
            this.toggle();
        }
    }
}