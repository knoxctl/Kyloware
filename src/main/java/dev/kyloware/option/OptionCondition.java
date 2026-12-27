package dev.kyloware.option;

@FunctionalInterface
public interface OptionCondition {
    boolean matches(Option<?> option);
}