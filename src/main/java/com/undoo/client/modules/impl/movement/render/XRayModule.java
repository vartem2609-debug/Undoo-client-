package com.undoo.client.modules.impl.movement.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import org.lwjgl.opengl.GL11;

public class XRayModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public XRayModule() {
        super(
            "XRay",
            "Block outline",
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
    public void onRender(RenderWorldLastEvent event) {
        if (mc.world == null || mc.player == null) return;

        RayTraceResult hit = mc.objectMouseOver;

        if (hit == null ||
            hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }

        BlockPos pos = hit.getBlockPos();

        if (mc.world.isAirBlock(pos)) return;

        double x = mc.getRenderManager().viewerPosX;
        double y = mc.getRenderManager().viewerPosY;
        double z = mc.getRenderManager().viewerPosZ;

        AxisAlignedBB box = new AxisAlignedBB(pos)
            .grow(0.002)
            .offset(-x, -y, -z);

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);

        GL11.glLineWidth(2.0F);
        GL11.glColor4f(0.3F, 0.8F, 1.0F, 1.0F);

        GL11.glBegin(GL11.GL_LINES);

        line(box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ);
        line(box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ);
        line(box.maxX, box.minY, box.maxZ, box.minX, box.minY, box.maxZ);
        line(box.minX, box.minY, box.maxZ, box.minX, box.minY, box.minZ);

        line(box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ);
        line(box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ);
        line(box.maxX, box.maxY, box.maxZ, box.minX, box.maxY, box.maxZ);
        line(box.minX, box.maxY, box.maxZ, box.minX, box.maxY, box.minZ);

        line(box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ);
        line(box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ);
        line(box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ);
        line(box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ);

        GL11.glEnd();

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void line(
        double x1, double y1, double z1,
        double x2, double y2, double z2
    ) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }
}
