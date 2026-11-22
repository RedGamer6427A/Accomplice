package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.util.Messages;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class ToggleDebugCommand {

    public static boolean isDebugging = false;
    @SuppressWarnings("SpellCheckingInspection")
    public static LiteralArgumentBuilder<FabricClientCommandSource> command(){
        return ClientCommands.literal("toggledebug").executes(context -> {
            isDebugging = !isDebugging;
            Messages.displayInfoMessage((isDebugging ? "<green>Enabled" : "<red>Disabled") + " <reset>the debugger.");
            return 1;
        });
    }

}
