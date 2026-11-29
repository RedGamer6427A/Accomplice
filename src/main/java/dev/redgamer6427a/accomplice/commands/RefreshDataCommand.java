package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.service.RoundDataService;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

@Slf4j
public class RefreshDataCommand {
    @SuppressWarnings("SpellCheckingInspection")

    public static LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return ClientCommands.literal("refresh").executes(context -> {

            if (Minecraft.getInstance().player == null) return 1;

            Accomplice.setRoundDataService(new RoundDataService());

            Messages.displayInfoMessage("Cleared round data.");
            return 1;
        });
    }

}
