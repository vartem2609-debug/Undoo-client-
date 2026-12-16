
package com.undoo.client.modules.impl.movement.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;

import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class XRayModule extends Module {

    private static final int HORIZONTAL_RADIUS = 24;
    private static final int VERTICAL_RADIUS = 16;
    private static final int SCAN_INTERVAL = 20;
    private static final int MAX_ORES = 1200;

    private final Minecraft mc = Minecraft.getMinecraft();

    private final List<OreEntry> ores =
        new ArrayList<OreEntry>();

    private int scanTimer = 0;
    private int lastChunkX = Integer.MIN_VALUE;
    private int lastChunkZ = Integer.MIN_VALUE;

    private World lastWorld;

    public XRayModule() {
        super(
            "XRay",
            "Highlights ore blocks through solid blocks",
            ModuleCategory.RENDER
        );
    }

    @Override
    public void onEnable() {
        ores.clear();
        scanTimer = SCAN_INTERVAL;
        lastWorld = null;

        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);

        ores.clear();
        scanTimer = 0;
        lastWorld = null;

        lastChunkX = Integer.MIN_VALUE;
        lastChunkZ = Integer.MIN_VALUE;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled()) {
            return;
        }

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        if (mc.player == null || mc.world == null) {
            ores.clear();
            return;
        }

        if (lastWorld != mc.world) {
            lastWorld = mc.world;
            ores.clear();
            scanTimer = SCAN_INTERVAL;
        }

        int chunkX = mc.player.chunkCoordX;
        int chunkZ = mc.player.chunkCoordZ;

        if (chunkX != lastChunkX || chunkZ != lastChunkZ) {
            lastChunkX = chunkX;
            lastChunkZ = chunkZ;
            scanTimer = SCAN_INTERVAL;
        }

        scanTimer++;

        if (scanTimer >= SCAN_INTERVAL) {
            scanTimer = 0;
            scanOres();
        }
    }

    private void scanOres() {
        if (mc.world == null || mc.player == null) {
            return;
        }

        World world = mc.world;

        int centerX = mc.player.getPosition().getX();
        int centerY = mc.player.getPosition().getY();
        int centerZ = mc.player.getPosition().getZ();

        int minX = centerX - HORIZONTAL_RADIUS;
        int maxX = centerX + HORIZONTAL_RADIUS;

        int minY = Math.max(0, centerY - VERTICAL_RADIUS);
        int maxY = Math.min(255, centerY + VERTICAL_RADIUS);

        int minZ = centerZ - HORIZONTAL_RADIUS;
        int maxZ = centerZ + HORIZONTAL_RADIUS;

        List<OreEntry> found = new ArrayList<OreEntry>();

        BlockPos.MutableBlockPos mutable =
            new BlockPos.MutableBlockPos();

        outer:
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {

                    mutable.setPos(x, y, z);

                    if (!world.isBlockLoaded(mutable)) {
                        continue;
                    }

                    Block block = world.getBlockState(mutable)
                        .getBlock();

                    if (!isOre(block)) {
                        continue;
                    }

                    ResourceLocation registryName =
                        block.getRegistryName();

                    String name = registryName == null
                        ? "unknown_ore"
                        : registryName.getResourcePath();

                    found.add(new OreEntry(
                        new BlockPos(mutable),
                        name
                    ));

                    if (found.size() >= MAX_ORES) {
                        break outer;
                    }
                }
            }
        }

        ores.clear();
        ores.addAll(found);
    }

    private boolean isOre(Block block) {
        if (block == null) {
            return false;
        }

        if (block instanceof BlockOre) {
            return true;
        }

        ResourceLocation name = block.getRegistryName();

        if (name == null) {
            return false;
        }

        String path = name.getResourcePath()
            .toLowerCase();

        return path.contains("ore");
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!isEnabled()) {
            return;
        }

        if (mc.player == null || mc.world == null) {
            return;
        }

        if (ores.isEmpty()) {
            return;
        }

        double viewerX = mc.getRenderManager().viewerPosX;
        double viewerY = mc.getRenderManager().viewerPosY;
        double viewerZ = mc.getRenderManager().viewerPosZ;

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();

        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);

            GL11.glDepthMask(false);

            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(
                GL11.GL_SRC_ALPHA,
                GL11.GL_ONE_MINUS_SRC_ALPHA
            );

            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GL11.glLineWidth(2.0F);

            for (OreEntry ore : ores) {
                if (ore == null || ore.position == null) {
                    continue;
                }

                double distance = mc.player
                    .getDistanceSq(ore.position);

                if (distance > 40.0D * 40.0D) {
                    continue;
                }

                AxisAlignedBB box = new AxisAlignedBB(
                    ore.position
                ).offset(
                    -viewerX,
                    -viewerY,
                    -viewerZ
                );

                float[] color = getOreColor(ore.name);

                drawFilledBox(box, color);
                drawOutline(box, color);
            }

        } finally {
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private void drawFilledBox(
        AxisAlignedBB box,
        float[] color
    ) {
        GL11.glColor4f(
            color[0],
            color[1],
            color[2],
            0.22F
        );

        GL11.glBegin(GL11.GL_QUADS);

        // Bottom
        vertex(box.minX, box.minY, box.minZ);
        vertex(box.maxX, box.minY, box.minZ);
        vertex(box.maxX, box.minY, box.maxZ);
        vertex(box.minX, box.minY, box.maxZ);

        // Top
        vertex(box.minX, box.maxY, box.minZ);
        vertex(box.minX, box.maxY, box.maxZ);
        vertex(box.maxX, box.maxY, box.maxZ);
        vertex(box.maxX, box.maxY, box.minZ);

        // Front
        vertex(box.minX, box.minY, box.minZ);
        vertex(box.minX, box.maxY, box.minZ);
        vertex(box.maxX, box.maxY, box.minZ);
        vertex(box.maxX, box.minY, box.minZ);

        // Back
        vertex(box.minX, box.minY, box.maxZ);
        vertex(box.maxX, box.minY, box.maxZ);
        vertex(box.maxX, box.maxY, box.maxZ);
        vertex(box.minX, box.maxY, box.maxZ);

        // Left
        vertex(box.minX, box.minY, box.minZ);
        vertex(box.minX, box.minY, box.maxZ);
        vertex(box.minX, box.maxY, box.maxZ);
        vertex(box.minX, box.maxY, box.minZ);

        // Right
        vertex(box.maxX, box.minY, box.minZ);
        vertex(box.maxX, box.maxY, box.minZ);
        vertex(box.maxX, box.maxY, box.maxZ);
        vertex(box.maxX, box.minY, box.maxZ);

        GL11.glEnd();
    }

    private void drawOutline(
        AxisAlignedBB box,
        float[] color
    ) {
        GL11.glColor4f(
            color[0],
            color[1],
            color[2],
            1.0F
        );

        GL11.glBegin(GL11.GL_LINES);

        // Bottom
        line(box.minX, box.minY, box.minZ,
             box.maxX, box.minY, box.minZ);

        line(box.maxX, box.minY, box.minZ,
             box.maxX, box.minY, box.maxZ);

        line(box.maxX, box.minY, box.maxZ,
             box.minX, box.minY, box.maxZ);

        line(box.minX, box.minY, box.maxZ,
             box.minX, box.minY, box.minZ);

        // Top
        line(box.minX, box.maxY, box.minZ,
             box.maxX, box.maxY, box.minZ);

        line(box.maxX, box.maxY, box.minZ,
             box.maxX, box.maxY, box.maxZ);

        line(box.maxX, box.maxY, box.maxZ,
             box.minX, box.maxY, box.maxZ);

        line(box.minX, box.maxY, box.maxZ,
             box.minX, box.maxY, box.minZ);

        // Vertical
        line(box.minX, box.minY, box.minZ,
             box.minX, box.maxY, box.minZ);

        line(box.maxX, box.minY, box.minZ,
             box.maxX, box.maxY, box.minZ);

        line(box.maxX, box.minY, box.maxZ,
             box.maxX, box.maxY, box.maxZ);

        line(box.minX, box.minY, box.maxZ,
             box.minX, box.maxY, box.maxZ);

        GL11.glEnd();
    }

    private void vertex(
        double x,
        double y,
        double z
    ) {
        GL11.glVertex3d(x, y, z);
    }

    private void line(
        double x1, double y1, double z1,
        double x2, double y2, double z2
    ) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }

    private float[] getOreColor(String name) {
        if (name.contains("diamond")) {
            return new float[] { 0.1F, 0.9F, 1.0F };
        }

        if (name.contains("emerald")) {
            return new float[] { 0.1F, 1.0F, 0.2F };
        }

        if (name.contains("gold")) {
            return new float[] { 1.0F, 0.85F, 0.1F };
        }

        if (name.contains("iron")) {
            return new float[] { 0.85F, 0.85F, 0.85F };
        }

        if (name.contains("coal")) {
            return new float[] { 0.35F, 0.35F, 0.35F };
        }

        if (name.contains("redstone")) {
            return new float[] { 1.0F, 0.1F, 0.1F };
        }

        if (name.contains("lapis")) {
            return new float[] { 0.15F, 0.3F, 1.0F };
        }

        if (name.contains("quartz")) {
            return new float[] { 1.0F, 1.0F, 1.0F };
        }

        if (name.contains("copper")) {
            return new float[] { 0.9F, 0.45F, 0.2F };
        }

        return new float[] { 0.7F, 0.2F, 1.0F };
    }

    public int getFoundOreCount() {
        return ores.size();
    }

    private static class OreEntry {

        private final BlockPos position;
        private final String name;

        private OreEntry(BlockPos position, String name) {
            this.position = position;
            this.name = name;
        }
    }
}
