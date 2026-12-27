package dev.kyloware.option;

import dev.kyloware.client.Named;
import dev.kyloware.config.ConfigCodec;

import java.util.Objects;
import java.util.function.Predicate;

public abstract class Option<T> extends Named implements ValueSource<T>, ConfigCodec {
    private T defaultValue;
    public boolean expanded;
    public boolean visibilityDependency;
    public boolean opaqueColor;
    public boolean groupOnly;
    private Predicate<? super T> visibilityPredicate;
    private String configName;
    private String boundaryLabel;
    protected Runnable changeCallback;
    private T value;
    private T stagedValue;
    private T minimumValue;
    private T maximumValue;
    private T previousValue;
    private boolean numericBoundsEnabled;
    private boolean excludedFromConfig;
    private OptionCondition boundaryLabelCondition;

    public Option(String name, T defaultValue, T minimumValue, T maximumValue, Predicate<? super T> visibilityPredicate) {
        super(name);
        this.configName = this.getName();
        this.boundaryLabel = "";
        this.defaultValue = defaultValue;
        this.minimumValue = minimumValue;
        this.maximumValue = maximumValue;
        this.visibilityPredicate = visibilityPredicate;
        this.value = defaultValue;
        this.stagedValue = defaultValue;
        this.previousValue = defaultValue;
        this.numericBoundsEnabled = true;
    }

    public Option(String name, T defaultValue, Predicate<? super T> visibilityPredicate) {
        super(name);
        this.configName = this.getName();
        this.boundaryLabel = "";
        this.defaultValue = defaultValue;
        this.visibilityPredicate = visibilityPredicate;
        this.value = defaultValue;
        this.stagedValue = defaultValue;
        this.previousValue = defaultValue;
    }

    public Option(String name, T defaultValue) {
        super(name);
        this.configName = this.getName();
        this.boundaryLabel = "";
        this.defaultValue = defaultValue;
        this.value = defaultValue;
        this.stagedValue = defaultValue;
        this.previousValue = defaultValue;
    }

    public Option(String name, T defaultValue, T minimumValue, T maximumValue) {
        super(name);
        this.configName = this.getName();
        this.boundaryLabel = "";
        this.defaultValue = defaultValue;
        this.minimumValue = minimumValue;
        this.maximumValue = maximumValue;
        this.value = defaultValue;
        this.stagedValue = defaultValue;
        this.previousValue = defaultValue;
        this.numericBoundsEnabled = true;
    }

    public void reset() {
        this.setValue(this.defaultValue);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || this.getClass() != other.getClass()) {
            return false;
        }
        if (!super.equals(other)) {
            return false;
        }
        Option<?> otherOption = (Option<?>) other;
        return Objects.equals(this.configName, otherOption.configName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), this.configName);
    }

    @Override
    public T getValue() {
        return this.value;
    }

    public String getValueTypeName(Object candidate) {
        return candidate.getClass().getSimpleName();
    }

    public boolean hasStringValue() {
        return this.value instanceof String;
    }

    public T getPreviousValue() {
        return this.previousValue;
    }

    public T getStagedValue() {
        return this.stagedValue;
    }

    public boolean shouldDisplayBoundaryLabel() {
        return this.hasNumericValue()
                && this.boundaryLabel != null
                && !this.boundaryLabel.isEmpty()
                && this.boundaryLabelCondition != null
                && this.boundaryLabelCondition.matches(this);
    }

    @Override
    public String getConfigName() {
        return this.configName;
    }

    public T getMaximumValue() {
        return this.maximumValue;
    }

    public boolean isAtMaximum() {
        return Objects.equals(this.maximumValue, this.value);
    }

    public boolean isAtMinimum() {
        return Objects.equals(this.minimumValue, this.value);
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    @SafeVarargs
    public final Option<T> dependsOn(Option<?>... dependencies) {
        Predicate<T> predicate = ignored -> {
            for (Option<?> dependency : dependencies) {
                if (dependency.groupOnly || dependency.visibilityDependency) {
                    if (!dependency.isExpanded() || !dependency.isVisible()) {
                        return false;
                    }
                } else if (!(Boolean) dependency.getValue()) {
                    return false;
                }
            }
            return true;
        };
        this.addVisibilityPredicate(predicate);
        return this;
    }

    public final Option<T> setBoundaryLabel(String label, OptionCondition condition) {
        this.boundaryLabel = label;
        this.boundaryLabelCondition = condition;
        return this;
    }

    public void setExcludedFromConfig(boolean excluded) {
        this.excludedFromConfig = excluded;
    }

    public Option<T> forceOpaqueColor() {
        this.opaqueColor = true;
        return this;
    }

    public void runChangeCallback() {
        if (this.changeCallback != null) {
            try {
                this.changeCallback.run();
            } catch (Throwable ignored) {
            }
        }
    }

    public boolean isGroupOnly() {
        return this.groupOnly;
    }

    public boolean isExpanded() {
        return this.expanded && this.visibilityDependency;
    }

    public boolean isVisible() {
        return this.visibilityPredicate == null || this.visibilityPredicate.test(this.value);
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public boolean isNumericBoundsEnabled() {
        return this.numericBoundsEnabled;
    }

    public void disableNumericBounds() {
        this.numericBoundsEnabled = false;
    }

    public boolean isExcludedFromConfig() {
        return this.excludedFromConfig;
    }

    public boolean hasNumericValue() {
        return this.value instanceof Number;
    }

    public void setChangeCallback(Runnable callback) {
        this.changeCallback = callback;
    }

    public void setStagedValue(T stagedValue) {
        this.stagedValue = stagedValue;
    }

    public boolean hasEnumValue() {
        return this.value instanceof Enum<?>;
    }

    public void setValue(T newValue) {
        this.setStagedValue(newValue);
        if (this.numericBoundsEnabled
                && newValue instanceof Number requested
                && this.minimumValue instanceof Number min
                && this.maximumValue instanceof Number max) {
            if (requested.floatValue() < min.floatValue()) {
                this.setStagedValue(this.minimumValue);
            } else if (requested.floatValue() > max.floatValue()) {
                this.setStagedValue(this.maximumValue);
            }
        }
        this.value = this.stagedValue;
        if (this.value != this.previousValue) {
            this.runChangeCallback();
        }
        this.previousValue = this.value;
    }

    public abstract void parseValue(String serializedValue);

    public void addVisibilityPredicate(Predicate<? super T> predicate) {
        if (this.visibilityPredicate == null) {
            this.visibilityPredicate = predicate;
        } else {
            Predicate<? super T> previous = this.visibilityPredicate;
            this.visibilityPredicate = candidate -> previous.test(candidate) && predicate.test(candidate);
        }
    }

    public Option<T> markAsGroup() {
        this.groupOnly = true;
        this.markVisibilityDependency();
        return this;
    }

    public Option<T> markVisibilityDependency() {
        this.visibilityDependency = true;
        return this;
    }

    public T getMinimumValue() {
        return this.minimumValue;
    }

    public void setDefaultValue(T defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getBoundaryLabel() {
        return this.boundaryLabel;
    }
}