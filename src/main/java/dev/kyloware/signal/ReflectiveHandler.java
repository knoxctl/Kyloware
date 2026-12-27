package dev.kyloware.signal;

import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.function.Consumer;

public final class ReflectiveHandler implements SignalHandler {
    private final Class<?> signalType;
    private final boolean staticHandler;
    private final int priority;
    private final Consumer<Object> consumer;

    @SuppressWarnings("unchecked")
    public ReflectiveHandler(Class<?> declaringClass, Object subscriber, Method method) {
        this.signalType = method.getParameterTypes()[0];
        this.staticHandler = Modifier.isStatic(method.getModifiers());
        this.priority = method.getAnnotation(Subscribe.class).priority();
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(declaringClass, MethodHandles.lookup());
            MethodType handlerType = MethodType.methodType(void.class, this.signalType);
            MethodHandle implementation = this.staticHandler
                    ? lookup.findStatic(declaringClass, method.getName(), handlerType)
                    : lookup.findVirtual(declaringClass, method.getName(), handlerType);
            MethodType factoryType = this.staticHandler
                    ? MethodType.methodType(Consumer.class)
                    : MethodType.methodType(Consumer.class, declaringClass);
            MethodHandle factory = LambdaMetafactory.metafactory(
                    lookup, "accept", factoryType,
                    MethodType.methodType(void.class, Object.class), implementation, handlerType
            ).getTarget();
            this.consumer = this.staticHandler
                    ? (Consumer<Object>) factory.invoke()
                    : (Consumer<Object>) factory.invoke(subscriber);
        } catch (Throwable failure) {
            throw new IllegalStateException("Cannot register signal handler " + method, failure);
        }
    }

    @Override
    public Class<?> getSignalType() {
        return this.signalType;
    }

    @Override
    public boolean isStatic() {
        return this.staticHandler;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public void call(Object signal) {
        this.consumer.accept(signal);
    }
}