package dev.redgamer6427a.accomplice.commands;


import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.util.Messages;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class ToggleMinimessageViewerCommand {

    public static boolean isEnabled = false;
    @SuppressWarnings("SpellCheckingInspection")

    public static LiteralArgumentBuilder<FabricClientCommandSource> command(){
        return ClientCommands.literal("toggleminiviewer").executes(context -> {
            isEnabled = !isEnabled;
            Messages.displayInfoMessage((isEnabled ? "<green>Enabled" : "<red>Disabled") + " <reset>the minimessage viewer.");
            return 1;
        });
    }

}
