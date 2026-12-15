package com.undoo.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = UndooMod.MODID, name = "Undoo Client", version = UndooMod.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class UndooMod {
    public static final String MODID = "undoo";
    public static final String VERSION = "1.1.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        UndooConfig.load();
        MinecraftForge.EVENT_BUS.register(new UndooEvents());
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new CommandUndoo());
    }
}
