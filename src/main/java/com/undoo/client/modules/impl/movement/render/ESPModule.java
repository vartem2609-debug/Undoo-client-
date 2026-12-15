
package com.undoo.client.modules.impl.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;

import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import org.lwjgl.opengl.GL11;

public class ESPModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public ESPModule() {
        super(
            "ESP",
            "Highlights visible entities except yourself",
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
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled() || mc.player == null || mc.world == null) {
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableLighting();

        GlStateManager.tryBlendFuncSeparate(
            GL11.GL_SRC_ALPHA,
            GL11.GL_ONE_MINUS_SRC_ALPHA,
            GL11.GL_ONE,
            GL11.GL_ZERO
        );

        GL11.glLineWidth(1.8F);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        for (Entity entity : mc.world.loadedEntityList) {
            if (entity == mc.player || entity.isDead) {
                continue;
            }

            if (entity.isInvisibleToPlayer(mc.player)) {
                continue;
            }

            AxisAlignedBB box = entity.getEntityBoundingBox();

            double x = mc.getRenderManager().viewerPosX;
            double y = mc.getRenderManager().viewerPosY;
            double z = mc.getRenderManager().viewerPosZ;

            box = box.offset(-x, -y, -z);

            buffer.begin(
                GL11.GL_LINES,
                DefaultVertexFormats.POSITION_COLOR
            );

            drawBox(buffer, box);

            tessellator.draw();
        }

        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawBox(
        BufferBuilder buffer,
        AxisAlignedBB box
    ) {
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;

        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;

        drawLine(buffer, minX, minY, minZ, maxX, minY, minZ);
        drawLine(buffer, maxX, minY, minZ, maxX, minY, maxZ);
        drawLine(buffer, maxX, minY, maxZ, minX, minY, maxZ);
        drawLine(buffer, minX, minY, maxZ, minX, minY, minZ);

        drawLine(buffer, minX, maxY, minZ, maxX, maxY, minZ);
        drawLine(buffer, maxX, maxY, minZ, maxX, maxY, maxZ);
        drawLine(buffer, maxX, maxY, maxZ, minX, maxY, maxZ);
        drawLine(buffer, minX, maxY, maxZ, minX, maxY, minZ);

        drawLine(buffer, minX, minY, minZ, minX, maxY, minZ);
        drawLine(buffer, maxX, minY, minZ, maxX, maxY, minZ);
        drawLine(buffer, maxX, minY, maxZ, maxX, maxY, maxZ);
        drawLine(buffer, minX, minY, maxZ, minX, maxY, maxZ);
    }

    private void drawLine(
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
