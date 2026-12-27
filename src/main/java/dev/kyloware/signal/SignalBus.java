package dev.kyloware.signal;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SignalBus {
    private final Map<Object, List<SignalHandler>> instanceCache = Collections.synchronizedMap(new IdentityHashMap<>());
    private final Map<Class<?>, List<SignalHandler>> staticCache = new ConcurrentHashMap<>();
    private final Map<Class<?>, CopyOnWriteArrayList<SignalHandler>> handlersByType = new ConcurrentHashMap<>();

    public void register(Object subscriber) {
        this.registerHandlers(this.getOrCreate(subscriber.getClass(), subscriber), false);
    }

    public void unregister(Object subscriber) {
        this.unregisterHandlers(this.getOrCreate(subscriber.getClass(), subscriber), false);
    }

    public void registerStatic(Class<?> listenerClass) {
        this.registerHandlers(this.getOrCreate(listenerClass, null), true);
    }

    public void unregisterStatic(Class<?> listenerClass) {
        this.unregisterHandlers(this.getOrCreate(listenerClass, null), true);
    }

    private List<SignalHandler> getOrCreate(Class<?> listenerClass, Object subscriber) {
        if (subscriber == null) {
            return this.staticCache.computeIfAbsent(listenerClass, type -> this.collect(type, null));
        }
        synchronized (this.instanceCache) {
            return this.instanceCache.computeIfAbsent(subscriber, key -> this.collect(listenerClass, subscriber));
        }
    }

    private List<SignalHandler> collect(Class<?> listenerClass, Object subscriber) {
        List<SignalHandler> handlers = new ArrayList<>();
        for (Class<?> type = listenerClass; type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.isAnnotationPresent(Subscribe.class)
                        && method.getReturnType() == void.class
                        && method.getParameterCount() == 1
                        && !method.getParameterTypes()[0].isPrimitive()) {
                    handlers.add(new ReflectiveHandler(type, subscriber, method));
                }
            }
        }
        return List.copyOf(handlers);
    }

    private void registerHandlers(List<SignalHandler> handlers, boolean staticOnly) {
        for (SignalHandler handler : handlers) {
            if (!staticOnly || handler.isStatic()) {
                this.registerHandler(handler);
            }
        }
    }

    private void unregisterHandlers(List<SignalHandler> handlers, boolean staticOnly) {
        for (SignalHandler handler : handlers) {
            if (!staticOnly || handler.isStatic()) {
                this.unregisterHandler(handler);
            }
        }
    }

    public void registerHandler(SignalHandler handler) {
        CopyOnWriteArrayList<SignalHandler> handlers = this.handlersByType.computeIfAbsent(
                handler.getSignalType(), ignored -> new CopyOnWriteArrayList<>()
        );
        synchronized (handlers) {
            int index = 0;
            while (index < handlers.size() && handler.getPriority() <= handlers.get(index).getPriority()) {
                index++;
            }
            handlers.add(index, handler);
        }
    }

    public void unregisterHandler(SignalHandler handler) {
        List<SignalHandler> handlers = this.handlersByType.get(handler.getSignalType());
        if (handlers != null) {
            handlers.remove(handler);
        }
    }

    public Object dispatch(Object signal) {
        List<SignalHandler> handlers = this.handlersByType.get(signal.getClass());
        if (handlers != null) {
            for (SignalHandler handler : handlers) {
                handler.call(signal);
            }
        }
        return signal;
    }

    public CancellableSignal dispatchCancellable(CancellableSignal signal) {
        List<SignalHandler> handlers = this.handlersByType.get(signal.getClass());
        if (handlers != null) {
            signal.resetCancellation();
            for (SignalHandler handler : handlers) {
                handler.call(signal);
                if (signal.isCancelled()) {
                    break;
                }
            }
        }
        return signal;
    }
}