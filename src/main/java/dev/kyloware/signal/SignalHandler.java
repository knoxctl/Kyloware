package dev.kyloware.signal;

public interface SignalHandler {
    boolean isStatic();

    Class<?> getSignalType();

    int getPriority();

    void call(Object signal);
}