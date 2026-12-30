package dev.kyloware.util;

public class ElapsedTimer {
    private long lastReset = System.currentTimeMillis();

    public void reset() {
        this.lastReset = System.currentTimeMillis();
    }

    public void clear() {
        this.lastReset = 0L;
    }

    public boolean hasElapsed(long millis) {
        return System.currentTimeMillis() - this.lastReset >= millis;
    }

    public long elapsedMillis() {
        return System.currentTimeMillis() - this.lastReset;
    }
}