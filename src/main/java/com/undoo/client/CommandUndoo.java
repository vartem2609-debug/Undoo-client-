
package com.undoo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import java.util.Arrays;
import java.util.List;

public class CommandUndoo extends CommandBase {

    @Override
    public String getName() {
        return "undoo";
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList("undoocfg");
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/undoo";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(net.minecraft.server.MinecraftServer server,
                        ICommandSender sender, String[] args) {
        Minecraft.getMinecraft().displayGuiScreen(new UndooGui());
    }
}
