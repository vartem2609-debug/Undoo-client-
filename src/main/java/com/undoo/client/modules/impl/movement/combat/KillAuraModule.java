package com.undoo.client.modules.impl.combat;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;
import com.undoo.client.modules.settings.BooleanSetting;
import com.undoo.client.modules.settings.SliderSetting;
import com.undoo.client.modules.settings.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class KillAuraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    private final SliderSetting range = new SliderSetting("Range", 4.0f, 1.0f, 100.0f, 0.5f);
    private final SliderSetting cps = new SliderSetting("CPS", 10.0f, 1.0f, 20.0f, 1.0f);
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final ModeSetting sortMode = new ModeSetting("Sort", "Distance", "Distance", "Health");

    private long lastAttack = 0L;
    private EntityLivingBase target = null;

    public KillAuraModule() {
        super("KillAura", "Auto attacks entities in range", ModuleCategory.COMBAT);

        addSetting(range);
        addSetting(cps);
        addSetting(players);
        addSetting(mobs);
        addSetting(rotate);
        addSetting(sortMode);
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

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END) return;
        if (mc.player == null || mc.world == null) return;

        if (target == null || !isValid(target)) {
            target = findTarget();
        }
        if (target == null) return;

        if (rotate.getValue()) {
            faceEntity(target);
        }

        long now = System.currentTimeMillis();
        long delay = (long) (1000.0 / cps.getValue());
        if (now - lastAttack >= delay && mc.player.getDistance(target) <= range.getValue()) {
            mc.playerController.attackEntity(mc.player, target);
            mc.player.swingArm(EnumHand.MAIN_HAND);
            lastAttack = now;
        }
    }

    private EntityLivingBase findTarget() {
        List<EntityLivingBase> candidates = mc.world.getEntitiesWithinAABB(EntityLivingBase.class,
                        mc.player.getEntityBoundingBox().grow(range.getValue()))
                .stream()
                .filter(this::isValid)
                .sorted(sortMode.getValue().equals("Health")
                        ? Comparator.comparingDouble(EntityLivingBase::getHealth)
                        : Comparator.comparingDouble(e -> e.getDistance(mc.player)))
                .collect(Collectors.toList());

        return candidates.isEmpty() ? null : candidates.get(0);
    }

    private boolean isValid(EntityLivingBase e) {
        if (e == null || e == mc.player || !e.isEntityAlive()) return false;
        if (e instanceof EntityPlayer && !players.getValue()) return false;
        if (!(e instanceof EntityPlayer) && !mobs.getValue()) return false;
        if (e.isInvisible()) return false;
        if (mc.player.getDistance(e) > range.getValue()) return false;
        return true;
    }

    private void faceEntity(Entity entity) {
        double dx = entity.posX - mc.player.posX;
        double dy = entity.posY + entity.getEyeHeight() - (mc.player.posY + mc.player.getEyeHeight());
        double dz = entity.posZ - mc.player.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        mc.player.rotationYaw = yaw;
        mc.player.rotationPitch = pitch;
    }
    }
