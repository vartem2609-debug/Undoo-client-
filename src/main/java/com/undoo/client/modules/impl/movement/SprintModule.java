package com.undoo.client.modules.impl.movement;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;

public class SprintModule extends Module {

    public SprintModule() {
        super(
            "Sprint",
            "Automatically sprints while moving",
            ModuleCategory.MOVEMENT
        );
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) return;

        if (mc.player.moveForward > 0.01F
            && !mc.player.isSneaking()) {

            mc.player.setSprinting(true);
        }
    }
}
