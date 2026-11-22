package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.manager.SidebarTitle;
import dev.redgamer6427a.accomplice.manager.TabManager;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;

import java.util.Objects;

@Slf4j
public class DumpDisplayCommand {
    @SuppressWarnings("SpellCheckingInspection")

    public static LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return ClientCommands.literal("dumpdisplay").executes(context -> {

            if (Minecraft.getInstance().player == null) return 1;

            try {
                log.info(
                        "HEADER: {}", MiniMessage.miniMessage()
                                                 .serialize(Objects.requireNonNull(MinecraftClientAudiences.of()
                                                                                                           .asAdventure(
                                                                                                                   TabManager.getCurrentTabList())))
                                                 .stripTrailing()
                );

                log.info(
                        "SCORE TITLE: {}", MiniMessage.miniMessage()
                                                      .serialize(Objects.requireNonNull(MinecraftClientAudiences.of()
                                                                                                                .asAdventure(
                                                                                                                        SidebarTitle.getCurrentTitle())))
                                                      .stripTrailing()
                );

                if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getItemHeldByArm(
                        HumanoidArm.RIGHT).getCustomName() != null) {
                    log.info(
                            "ITEM: {}", MiniMessage.miniMessage()
                                                   .serialize(Objects.requireNonNull(MinecraftClientAudiences.of()
                                                                                                             .asAdventure(
                                                                                                                     Minecraft.getInstance().player.getItemHeldByArm(
                                                                                                                                      HumanoidArm.RIGHT)
                                                                                                                                                   .getCustomName())))
                                                   .stripTrailing()
                    );
                }

                Messages.displayInfoMessage("Dumped the display info.");
                return 1;
            } catch (Exception e) {
                log.error("Something went wrong while dumping the display info.", e);
                Messages.displayErrorMessage("Something went wrong while dumping the display info.");
                return 1;
            }

        });
    }

}
