package com.undoo.client;

import com.undoo.client.modules.ModuleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;

import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class UndooEvents {

    private boolean hadFly;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null || mc.world == null) return;

        // Старая система Fly
        if (UndooConfig.fly) {
            mc.player.capabilities.allowFlying = true;
            mc.player.capabilities.isFlying = true;
            hadFly = true;
        } else if (hadFly) {
            mc.player.capabilities.isFlying = false;
            mc.player.capabilities.allowFlying = mc.player.isCreative();
            hadFly = false;
        }

        // Старая система Speed
        if (UndooConfig.speed && mc.player.ticksExisted % 40 == 0) {
            mc.player.addPotionEffect(
                new PotionEffect(MobEffects.SPEED, 80, 1, false, false)
            );
        }

        // Старая система FullBright
        if (UndooConfig.fullBright && mc.player.ticksExisted % 80 == 0) {
            mc.player.addPotionEffect(
                new PotionEffect(MobEffects.NIGHT_VISION, 300, 0, false, false)
            );
        }

        // Старая система Sprint
        if (UndooConfig.sprint
            && mc.player.moveForward > 0.01F
            && !mc.player.isSneaking()) {
            mc.player.setSprinting(true);
        }

        // Новая модульная система
        ModuleManager.updateModules();
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        Minecraft mc = Minecraft.getMinecraft();

        if (UndooConfig.noFall
            && mc.player != null
            && event.getEntityLiving() == mc.player) {
            event.setCanceled(true);
        }
    }
}
