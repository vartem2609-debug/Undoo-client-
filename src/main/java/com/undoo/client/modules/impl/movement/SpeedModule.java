package com.undoo.client.modules.impl.movement;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;
import com.undoo.client.modules.settings.SliderSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;

public class SpeedModule extends Module {

    private final SliderSetting multiplier =
        new SliderSetting("Multiplier", 1.5, 1.0, 3.0, 0.1);

    public SpeedModule() {
        super(
            "Speed",
            "Changes movement speed",
            ModuleCategory.MOVEMENT
        );

        addSetting(multiplier);
    }

    @Override
    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null || mc.world == null) return;

        int amplifier = (int) Math.round(multiplier.getValue()) - 1;

        mc.player.addPotionEffect(
            new PotionEffect(
                MobEffects.SPEED,
                20,
                Math.max(0, amplifier),
                false,
                false
            )
        );
    }
}
