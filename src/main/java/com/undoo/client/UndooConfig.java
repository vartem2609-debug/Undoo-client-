package com.undoo.client;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;
import java.io.File;

public final class UndooConfig {
    private static Configuration cfg;
    public static boolean fly, speed, fullBright, noFall, sprint;
    public static int accent = 0xAA66FF;
    public static int alpha = 220;
    public static int menuX = -1, menuY = -1;

    private UndooConfig() {}

    public static void load() {
        File file = new File(Loader.instance().getConfigDir(), "undoo-client.cfg");
        cfg = new Configuration(file);
        fly = cfg.getBoolean("Fly", "modules", false, "Creative-style flight for your single-player world.");
        speed = cfg.getBoolean("Speed", "modules", false, "Movement speed.");
        fullBright = cfg.getBoolean("FullBright", "modules", false, "Night vision effect.");
        noFall = cfg.getBoolean("NoFall", "modules", false, "Cancels fall damage in single-player.");
        sprint = cfg.getBoolean("Sprint", "modules", false, "Automatically sprint while moving.");
        accent = cfg.getInt("AccentColor", "appearance", 0xAA66FF, 0, 0xFFFFFF, "Menu accent RGB.");
        alpha = cfg.getInt("MenuAlpha", "appearance", 220, 40, 255, "Menu opacity.");
        menuX = cfg.getInt("MenuX", "appearance", -1, -1, 10000, "Menu X position.");
        menuY = cfg.getInt("MenuY", "appearance", -1, -1, 10000, "Menu Y position.");
        if (cfg.hasChanged()) cfg.save();
    }

    public static void save() {
        if (cfg == null) return;
        cfg.get("modules", "Fly", false).set(fly);
        cfg.get("modules", "Speed", false).set(speed);
        cfg.get("modules", "FullBright", false).set(fullBright);
        cfg.get("modules", "NoFall", false).set(noFall);
        cfg.get("modules", "Sprint", false).set(sprint);
        cfg.get("appearance", "AccentColor", 0xAA66FF).set(accent);
        cfg.get("appearance", "MenuAlpha", 220).set(alpha);
        cfg.get("appearance", "MenuX", -1).set(menuX);
        cfg.get("appearance", "MenuY", -1).set(menuY);
        cfg.save();
    }
}
