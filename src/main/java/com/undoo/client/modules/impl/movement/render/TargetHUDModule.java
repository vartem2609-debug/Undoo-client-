
package com.undoo.client.modules.impl.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TargetHUDModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    private EntityPlayer target;

    public TargetHUDModule() {
        super(
            "TargetHUD",
            "Displays nearby player information",
            ModuleCategory.RENDER
        );
    }

    @Override
    public void onEnable() {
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

        double closest = 36.0D;

        for (EntityPlayer player : mc.world.playerEntities) {
            if (player == mc.player || player.isDead) {
                continue;
            }

            double distance = mc.player.getDistanceSq(player);

            if (distance < closest) {
                closest = distance;
                target = player;
            }
        }
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (!isEnabled()
                || event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        if (mc.player == null || mc.world == null) {
            return;
        }

        findTarget();

        if (target == null) {
            return;
        }

        int x = 12;
        int y = 55;

        int width = 145;
        int height = 48;

        Gui.drawRect(
            x, y,
            x + width, y + height,
            0xE5101018
        );

        Gui.drawRect(
            x, y,
            x + 3, y + height,
            0xFFA45CFF
        );

        mc.fontRenderer.drawStringWithShadow(
            target.getName(),
            x + 10,
            y + 7,
            0xFFFFFFFF
        );

        float health = target.getHealth();
        float maxHealth = target.getMaxHealth();

        float percentage = maxHealth <= 0
            ? 0
            : Math.max(0, Math.min(1, health / maxHealth));

        Gui.drawRect(
            x + 10, y + 25,
            x + 135, y + 31,
            0xFF393442
        );

        Gui.drawRect(
            x + 10, y + 25,
            x + 10 + (int)(125 * percentage),
            y + 31,
            0xFFA45CFF
        );

        String healthText = String.format(
            "%.1f HP",
            health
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
            x + 88,
            y + 35,
            0xFFBDA5E8
        );
    }
}
