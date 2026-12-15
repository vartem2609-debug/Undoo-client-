package com.undoo.client.modules.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(
        String name,
        String defaultValue,
        String... modes
    ) {
        super(name, defaultValue);

        this.modes = Arrays.asList(modes);

        if (!this.modes.contains(defaultValue) && !this.modes.isEmpty()) {
            setValue(this.modes.get(0));
        }
    }

    public List<String> getModes() {
        return modes;
    }

    public void next() {
        if (modes.isEmpty()) return;

        int index = modes.indexOf(getValue());
        setValue(modes.get((index + 1) % modes.size()));
    }

    public void previous() {
        if (modes.isEmpty()) return;

        int index = modes.indexOf(getValue());

        if (index < 0) index = 0;

        setValue(modes.get(
            (index - 1 + modes.size()) % modes.size()
        ));
    }

    public boolean isMode(String mode) {
        return getValue().equalsIgnoreCase(mode);
    }

    @Override
    public void setValue(String value) {
        if (modes != null && modes.contains(value)) {
            super.setValue(value);
        }
    }
}
