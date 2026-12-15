package com.undoo.client;

import com.undoo.client.modules.ModuleInitializer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(
    modid = UndooMod.MODID,
    name = "Undoo Client",
    version = UndooMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class UndooMod {

    public static final String MODID = "undoo";
    public static final String VERSION = "1.1.0";

    private static KeyBinding openMenu;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        UndooConfig.load();

        ModuleInitializer.registerModules();

        MinecraftForge.EVENT_BUS.register(new UndooEvents());

        openMenu = new KeyBinding(
            "key.undoo.open",
            Keyboard.KEY_RSHIFT,
            "key.categories.undoo"
        );

        ClientRegistry.registerKeyBinding(openMenu);

        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openMenu != null && openMenu.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new UndooGui());
        }
    }
}
