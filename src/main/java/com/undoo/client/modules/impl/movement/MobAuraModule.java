
package com.undoo.client.modules.impl.combat;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import org.lwjgl.opengl.GL11;

public class MobAuraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    private EntityLivingBase target;
    private static final double RANGE = 16.0D;

    public MobAuraModule() {
        super(
            "MobAura",
            "Finds and highlights the nearest mob",
            ModuleCategory.COMBAT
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

    @Override
    public void onUpdate() {
        if (mc.player == null || mc.world == null) {
            target = null;
            return;
        }

        target = null;
        double bestDistance = RANGE * RANGE;

        for (Entity entity : mc.world.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }

            if (entity instanceof EntityPlayer) {
                continue;
            }

            EntityLivingBase living = (EntityLivingBase) entity;

            if (!living.isEntityAlive()) {
                continue;
            }

            double distanceSq = mc.player.getDistanceSq(living);

            if (distanceSq < bestDistance) {
                bestDistance = distanceSq;
                target = living;
            }
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text event) {
        if (!isEnabled() || mc.player == null) {
            return;
        }

        String text;

        if (target == null) {
            text = "MobAura: no mob";
        } else {
            double distance = mc.player.getDistance(target);

            text = "MobAura: " + target.getName()
                + " | " + Math.round(distance * 10.0D) / 10.0D
                + "m";
        }

        mc.fontRenderer.drawStringWithShadow(
            text,
            8,
            8,
            0xFFA45CFF
        );
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled() || target == null || mc.getRenderManager() == null) {
            return;
        }

        AxisAlignedBB box = target.getEntityBoundingBox().grow(0.05D);

        double x = mc.getRenderManager().viewerPosX;
        double y = mc.getRenderManager().viewerPosY;
        double z = mc.getRenderManager().viewerPosZ;

        box = box.offset(-x, -y, -z);

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
            GL11.GL_SRC_ALPHA,
            GL11.GL_ONE_MINUS_SRC_ALPHA,
            GL11.GL_ONE,
            GL11.GL_ZERO
        );

        GL11.glLineWidth(2.0F);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;

        addLine(buffer, minX, minY, minZ, maxX, minY, minZ);
        addLine(buffer, maxX, minY, minZ, maxX, minY, maxZ);
        addLine(buffer, maxX, minY, maxZ, minX, minY, maxZ);
        addLine(buffer, minX, minY, maxZ, minX, minY, minZ);

        addLine(buffer, minX, maxY, minZ, maxX, maxY, minZ);
        addLine(buffer, maxX, maxY, minZ, maxX, maxY, maxZ);
        addLine(buffer, maxX, maxY, maxZ, minX, maxY, maxZ);
        addLine(buffer, minX, maxY, maxZ, minX, maxY, minZ);

        addLine(buffer, minX, minY, minZ, minX, maxY, minZ);
        addLine(buffer, maxX, minY, minZ, maxX, maxY, minZ);
        addLine(buffer, maxX, minY, maxZ, maxX, maxY, maxZ);
        addLine(buffer, minX, minY, maxZ, minX, maxY, maxZ);

        tessellator.draw();

        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void addLine(
        BufferBuilder buffer,
        double x1, double y1, double z1,
        double x2, double y2, double z2
    ) {
        buffer.pos(x1, y1, z1)
            .color(164, 92, 255, 255)
            .endVertex();

        buffer.pos(x2, y2, z2)
            .color(164, 92, 255, 255)
            .endVertex();
    }
}
