
package com.undoo.client.modules;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModuleSettings {

    private final Map<String, Object> settings =
        new LinkedHashMap<String, Object>();

    public void addBoolean(String name, boolean defaultValue) {
        settings.put(name, defaultValue);
    }

    public void addNumber(String name, double defaultValue) {
        settings.put(name, defaultValue);
    }

    public void addMode(String name, String defaultValue) {
        settings.put(name, defaultValue);
    }

    public boolean getBoolean(String name) {
        Object value = settings.get(name);

        return value instanceof Boolean
            ? (Boolean) value : false;
    }

    public double getNumber(String name) {
        Object value = settings.get(name);

        return value instanceof Number
            ? ((Number) value).doubleValue() : 0.0;
    }

    public String getMode(String name) {
        Object value = settings.get(name);

        return value instanceof String
            ? (String) value : "";
    }

    public void setBoolean(String name, boolean value) {
        if (settings.get(name) instanceof Boolean) {
            settings.put(name, value);
        }
    }

    public void setNumber(String name, double value) {
        if (settings.get(name) instanceof Number) {
            settings.put(name, value);
        }
    }

    public void setMode(String name, String value) {
        if (settings.get(name) instanceof String) {
            settings.put(name, value);
        }
    }

    public boolean contains(String name) {
        return settings.containsKey(name);
    }

    public void clear() {
        settings.clear();
    }
}
