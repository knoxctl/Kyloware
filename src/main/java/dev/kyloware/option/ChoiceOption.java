package dev.kyloware.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.List;

public class ChoiceOption<E extends Enum<E>> extends Option<E> {
    private final List<E> choices;

    public ChoiceOption(String name, E defaultValue) {
        super(name, defaultValue);
        this.choices = Arrays.asList(defaultValue.getDeclaringClass().getEnumConstants());
    }

    public List<E> getChoices() {
        return this.choices;
    }

    public E next() {
        int index = this.choices.indexOf(this.getValue());
        E next = this.choices.get((index + 1) % this.choices.size());
        this.setValue(next);
        return next;
    }

    public E previous() {
        int index = this.choices.indexOf(this.getValue());
        E prev = this.choices.get((index - 1 + this.choices.size()) % this.choices.size());
        this.setValue(prev);
        return prev;
    }

    @Override
    public void parseValue(String serializedValue) {
        for (E choice : this.choices) {
            if (choice.name().equalsIgnoreCase(serializedValue)) {
                this.setValue(choice);
                return;
            }
        }
    }

    @Override
    public void fromJson(JsonElement json) {
        if (json != null && json.isJsonPrimitive()) {
            this.parseValue(json.getAsString());
        }
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(this.getValue().name());
    }
}