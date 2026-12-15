
package com.undoo.client.modules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {

    private static final List<Module> MODULES =
        new ArrayList<Module>();

    public static void register(Module module) {
        if (module == null) return;

        for (Module existing : MODULES) {
            if (existing.getName().equalsIgnoreCase(module.getName())) {
                return;
            }
        }

        MODULES.add(module);
    }

    public static List<Module> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getModules(ModuleCategory category) {
        List<Module> result = new ArrayList<Module>();

        for (Module module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }

        return result;
    }

    public static Module getModule(String name) {
        if (name == null) return null;

        for (Module module : MODULES) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }

        return null;
    }

    public static void updateModules() {
        for (Module module : MODULES) {
            if (module.isEnabled()) {
                module.onUpdate();
            }
        }
    }

    public static void clear() {
        for (Module module : MODULES) {
            module.setEnabled(false);
        }

        MODULES.clear();
    }
}
