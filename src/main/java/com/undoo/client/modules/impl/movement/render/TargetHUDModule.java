
package com.undoo.client.modules.impl.movement.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TargetHUDModule extends Module {

    private static final double RANGE_SQUARED = 36.0D;

    private final Minecraft mc = Minecraft.getMinecraft();

    private EntityPlayer target;

    public TargetHUDModule() {
        super(
            "TargetHUD",
            "Shows the nearest player's health and distance",
            ModuleCategory.RENDER
        );
    }

    @Override
    public void onEnable() {
        target = null;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        target = null;
    }

    private void findTarget() {
        target = null;

        if (mc.player == null || mc.world == null) {
            return;
        }

        double closestDistance = RANGE_SQUARED;

        for (EntityPlayer player : mc.world.playerEntities) {
            if (player == mc.player || player.isDead
                    || player.getHealth() <= 0.0F) {
                continue;
            }

            double distance = mc.player.getDistanceSq(player);

            if (distance <= closestDistance) {
                closestDistance = distance;
                target = player;
            }
        }
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (!isEnabled()
                || event.getType() != RenderGameOverlayEvent.ElementType.ALL
                || mc.player == null
                || mc.world == null) {
            return;
        }

        findTarget();

        if (target == null) {
            return;
        }

        int x = 12;
        int y = 55;
        int width = 150;
        int height = 50;

        Gui.drawRect(
            x, y, x + width, y + height,
            0xE5101018
        );

        Gui.drawRect(
            x, y, x + 3, y + height,
            0xFFA45CFF
        );

        String playerName = mc.fontRenderer.trimStringToWidth(
            target.getName(), 128
        );

        mc.fontRenderer.drawStringWithShadow(
            playerName,
            x + 10,
            y + 7,
            0xFFFFFFFF
        );

        float health = Math.max(0.0F, target.getHealth());
        float maxHealth = Math.max(1.0F, target.getMaxHealth());
        float healthPercent = Math.min(1.0F, health / maxHealth);

        int barX = x + 10;
        int barY = y + 24;
        int barWidth = 130;

        Gui.drawRect(
            barX, barY,
            barX + barWidth, barY + 6,
            0xFF393442
        );

        Gui.drawRect(
            barX, barY,
            barX + (int)(barWidth * healthPercent),
            barY + 6,
            0xFFA45CFF
        );

        String healthText = String.format(
            "%.1f / %.1f HP", health, maxHealth
        );

        String distanceText = String.format(
            "%.1f m",
            mc.player.getDistance(target)
        );

        mc.fontRenderer.drawStringWithShadow(
            healthText,
            x + 10,
            y + 35,
            0xFFFFFFFF
        );

        mc.fontRenderer.drawStringWithShadow(
            distanceText,
            x + 105,
            y + 35,
            0xFFBDA5E8
        );
    }
}
