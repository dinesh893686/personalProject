package com.expensesharing.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Lightweight wrapper around strategy-specific knobs. Hides raw map usage
 * from the rest of the codebase and gives us a place to add typed accessors.
 */
public final class ExpenseMetadata {

    private final Map<String, Object> attributes;

    public ExpenseMetadata(Map<String, Object> attributes) {
        this.attributes = Collections.unmodifiableMap(new HashMap<>(Objects.requireNonNull(attributes, "attributes")));
    }

    public Map<String, Object> asMap() {
        return attributes;
    }

    public String getString(String key) {
        Object value = attributes.get(key);
        return value != null ? value.toString() : null;
    }

    public Number getNumber(String key) {
        Object value = attributes.get(key);
        if (value instanceof Number number) {
            return number;
        }
        return null;
    }
}











