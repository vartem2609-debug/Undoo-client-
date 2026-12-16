
package com.undoo.client.modules;

import com.undoo.client.modules.impl.movement.FlyModule;
import com.undoo.client.modules.impl.movement.NoFallModule;
import com.undoo.client.modules.impl.movement.SpeedModule;
import com.undoo.client.modules.impl.movement.SprintModule;

import com.undoo.client.modules.impl.combat.KillAuraModule;
import com.undoo.client.modules.impl.combat.MobAuraModule;
import com.undoo.client.modules.impl.render.ESPModule;

import com.undoo.client.modules.impl.movement.render.ArrayListModule;
import com.undoo.client.modules.impl.movement.render.TargetHUDModule;
import com.undoo.client.modules.impl.movement.render.XRayModule;

public final class ModuleInitializer {

    private static boolean initialized = false;

    private ModuleInitializer() {
    }

    public static void registerModules() {
        if (initialized) return;

        // Movement
        ModuleManager.register(new FlyModule());
        ModuleManager.register(new SpeedModule());
        ModuleManager.register(new SprintModule());
        ModuleManager.register(new NoFallModule());

        // Combat
        ModuleManager.register(new KillAuraModule());
        ModuleManager.register(new MobAuraModule());

        // Render
        ModuleManager.register(new XRayModule());
        ModuleManager.register(new ESPModule());
        ModuleManager.register(new ArrayListModule());
        ModuleManager.register(new TargetHUDModule());

        initialized = true;
    }
}
