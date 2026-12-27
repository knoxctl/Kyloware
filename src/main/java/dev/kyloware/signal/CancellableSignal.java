package dev.kyloware.signal;

public class CancellableSignal {
    private boolean cancelled;

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void resetCancellation() {
        this.cancelled = false;
    }

    public void cancel() {
        this.cancelled = true;
    }
}