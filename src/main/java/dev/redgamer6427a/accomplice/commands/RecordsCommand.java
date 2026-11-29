package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.screen.RecordsScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;

public class RecordsCommand {

    public static LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return ClientCommands.literal("records").executes(context -> {
            Minecraft.getInstance().execute(() -> {
                Minecraft.getInstance().gui.setScreen(RecordsScreen.create());

            });
            return 1;
        });

    }

}
