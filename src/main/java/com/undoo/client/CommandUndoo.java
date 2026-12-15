package com.undoo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;

public class CommandUndoo extends CommandBase {
    @Override public String getName() { return "UndooCFG"; }
    @Override public String getUsage(ICommandSender sender) { return "/UndooCFG"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public void execute(net.minecraft.server.MinecraftServer server, ICommandSender sender, String[] args) {
        Minecraft.getMinecraft().displayGuiScreen(new UndooGui());
    }
}
