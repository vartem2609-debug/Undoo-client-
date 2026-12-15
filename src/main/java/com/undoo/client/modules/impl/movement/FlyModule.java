package com.undoo.client.modules.impl.movement;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;

public class FlyModule extends Module {

    private boolean previousAllowFlying;
    private boolean previousFlying;

    public FlyModule() {
        super(
            "Fly",
            "Enables flight in permitted worlds",
            ModuleCategory.MOVEMENT
        );
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) return;

        previousAllowFlying = mc.player.capabilities.allowFlying;
        previousFlying = mc.player.capabilities.isFlying;

        mc.player.capabilities.allowFlying = true;
        mc.player.capabilities.isFlying = true;
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) return;

        mc.player.capabilities.isFlying = previousFlying;
        mc.player.capabilities.allowFlying = previousAllowFlying;
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null) return;

        mc.player.capabilities.allowFlying = true;
    }
}
