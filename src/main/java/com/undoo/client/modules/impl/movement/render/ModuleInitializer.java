
package com.undoo.client.modules;

import com.undoo.client.modules.impl.movement.FlyModule;
import com.undoo.client.modules.impl.movement.NoFallModule;
import com.undoo.client.modules.impl.movement.SpeedModule;
import com.undoo.client.modules.impl.movement.SprintModule;
import com.undoo.client.modules.impl.combat.KillAuraModule;
import com.undoo.client.modules.impl.movement.render.TargetHUDModule;
import com.undoo.client.modules.impl.movement.render.ArrayListModule;
public final class ModuleInitializer {

    private static boolean initialized = false;

    private ModuleInitializer() {
    }

    public static void registerModules() {
        if (initialized) {
            return;
        }

        ModuleManager.register(new FlyModule());
        ModuleManager.register(new SpeedModule());
        ModuleManager.register(new SprintModule());
        ModuleManager.register(new NoFallModule());
        ModuleManager.register(new KillAuraModule());
        ModuleManager.register(new TargetHUDModule());

        initialized = true;
    }
}

