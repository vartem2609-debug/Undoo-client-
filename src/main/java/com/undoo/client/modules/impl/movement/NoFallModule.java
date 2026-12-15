package com.undoo.client.modules.impl.movement;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

public class NoFallModule extends Module {

    public NoFallModule() {
        super(
            "NoFall",
            "Prevents fall damage in single-player",
            ModuleCategory.MOVEMENT
        );
    }

    @Override
    public void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null || mc.world == null) return;
        if (!mc.isSingleplayer()) return;

        if (event.getEntityLiving() == mc.player) {
            event.setCanceled(true);
        }
    }
}
