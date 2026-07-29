package net.fabric.titanium.config;

import java.util.function.Function;
import java.util.function.Predicate;

public class TiOption<T> {
    private final String key;
    private final String category;
    private final String name;
    private final String description;
    private final T defaultValue;
    private final T minValue;
    private final T maxValue;
    private final Function<T, String> toStr;
    private final Function<String, T> fromStr;
    private final Predicate<T> validator;
    private T value;
    private boolean dirty;

    public TiOption(String key, String category, String name, String description,
                    T defaultValue, T minValue, T maxValue,
                    Function<T, String> toStr, Function<String, T> fromStr,
                    Predicate<T> validator) {
        this.key = key;
        this.category = category;
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.toStr = toStr;
        this.fromStr = fromStr;
        this.validator = validator;
        this.value = defaultValue;
        this.dirty = false;
    }

    public static TiOption<Boolean> bool(String key, String category, String name, String description, boolean defaultValue) {
        return new TiOption<>(key, category, name, description, defaultValue, null, null,
                String::valueOf, Boolean::parseBoolean, v -> true);
    }

    public static TiOption<Integer> intOption(String key, String category, String name, String description,
                                              int defaultValue, int min, int max) {
        return new TiOption<>(key, category, name, description, defaultValue, min, max,
                String::valueOf, Integer::parseInt, v -> v >= min && v <= max);
    }

    public static TiOption<Double> doubleOption(String key, String category, String name, String description,
                                                double defaultValue, double min, double max) {
        return new TiOption<>(key, category, name, description, defaultValue, min, max,
                String::valueOf, Double::parseDouble, v -> v >= min && v <= max);
    }

    public static <T extends Enum<T>> TiOption<T> enumOption(String key, String category, String name, String description,
                                                              T defaultValue) {
        return new TiOption<>(key, category, name, description, defaultValue, null, null,
                Enum::name, s -> Enum.valueOf(defaultValue.getDeclaringClass(), s), v -> true);
    }

    public String getKey() { return key; }
    public String getCategory() { return category; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public T getDefaultValue() { return defaultValue; }
    public T getMinValue() { return minValue; }
    public T getMaxValue() { return maxValue; }

    public T getValue() { return value; }

    public void setValue(T newValue) {
        if (validator != null && !validator.test(newValue)) return;
        this.value = newValue;
        this.dirty = true;
    }

    public boolean isDirty() { return dirty; }
    public void clearDirty() { dirty = false; }

    public String serialize() { return toStr.apply(value); }

    public void deserialize(String str) {
        try {
            T parsed = fromStr.apply(str);
            if (validator == null || validator.test(parsed)) {
                this.value = parsed;
            }
        } catch (Exception e) {
            this.value = defaultValue;
        }
    }

    public void reset() {
        this.value = defaultValue;
        this.dirty = true;
    }
}
