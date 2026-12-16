package com.undoo.client.modules.impl.combat;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

public class KillAuraModule extends Module {

    public KillAuraModule() {
        super(
            "KillAura",
            "Combat module",
            ModuleCategory.COMBAT
        );
    }

    @Override
    public void onEnable() {
        // Combat module enabled
    }

    @Override
    public void onDisable() {
        // Combat module disabled
    }

    @Override
    public void onUpdate() {
        // Combat module update
    }
}
