
package com.undoo.client.modules.impl.movement.render;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;
import com.undoo.client.modules.ModuleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public ArrayListModule() {
        super(
            "ArrayList",
            "Shows enabled modules on the screen",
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
    public void onRender(RenderGameOverlayEvent.Post event) {
        if (!isEnabled()
                || event.getType() != RenderGameOverlayEvent.ElementType.ALL
                || mc.player == null) {
            return;
        }

        List<Module> enabled = new ArrayList<Module>();

        for (Module module : ModuleManager.getModules()) {
            if (module.isEnabled()) {
                enabled.add(module);
            }
        }

        Collections.sort(enabled, new Comparator<Module>() {
            @Override
            public int compare(Module a, Module b) {
                return Integer.compare(
                    mc.fontRenderer.getStringWidth(b.getName()),
                    mc.fontRenderer.getStringWidth(a.getName())
                );
            }
        });

        int screenWidth = event.getResolution().getScaledWidth();
        int y = 5;

        for (Module module : enabled) {
            String name = module.getName();

            int textWidth = mc.fontRenderer.getStringWidth(name);
            int x = screenWidth - textWidth - 8;

            Gui.drawRect(
                x - 5, y - 2,
                screenWidth, y + 11,
                0x900D0D16
            );

            Gui.drawRect(
                screenWidth - 2, y - 2,
                screenWidth, y + 11,
                0xFFA45CFF
            );

            mc.fontRenderer.drawStringWithShadow(
                name,
                x,
                y,
                0xFFFFFFFF
            );

            y += 13;
        }
    }
}
