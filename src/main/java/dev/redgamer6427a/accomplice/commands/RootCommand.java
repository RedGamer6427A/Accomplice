package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

@Slf4j
public class RootCommand {

    private LiteralArgumentBuilder<FabricClientCommandSource> root;

    public void init() {
        root = ClientCommands.literal("accomplice");
    }

    public LiteralArgumentBuilder<FabricClientCommandSource> get() {
        LiteralArgumentBuilder<FabricClientCommandSource> result = root;
        // so addNode warns
        root = null;
        return result;
    }

    public void addNode(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        if (root != null) {
            root.then(builder);
        } else {
            log.warn("Attempted to register the subcommand {} outside of the valid time!", builder.getLiteral());
        }

    }
}
