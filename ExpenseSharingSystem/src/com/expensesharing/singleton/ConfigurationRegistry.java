package com.expensesharing.singleton;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Read-mostly singleton used to expose application configuration. Shows how to
 * provide a shared service while keeping state immutable after boot.
 */
public final class ConfigurationRegistry {

    private static final ConfigurationRegistry INSTANCE = new ConfigurationRegistry();

    private final Map<String, String> settings = new ConcurrentHashMap<>();

    private ConfigurationRegistry() {
    }

    public static ConfigurationRegistry getInstance() {
        return INSTANCE;
    }

    public void load(Map<String, String> seed) {
        settings.clear();
        settings.putAll(seed);
    }

    public String get(String key, String defaultValue) {
        return settings.getOrDefault(key, defaultValue);
    }
}


