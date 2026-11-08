package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.SidebarTitle;
import dev.redgamer6427a.accomplice.util.TabManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class DumpDisplay {

    public static LiteralArgumentBuilder<FabricClientCommandSource> command(){
        return ClientCommands.literal("dumpdisplay").executes(context -> {

            try {
                LoggerFactory.getLogger(Accomplice.MOD_ID).info("HEADER: " + MiniMessage.miniMessage().serialize(
                        Objects.requireNonNull(
                                MinecraftClientAudiences.of().asAdventure(TabManager.getCurrentTabList()))).stripTrailing());

                LoggerFactory.getLogger(Accomplice.MOD_ID).info("SCORE TITLE: " + MiniMessage.miniMessage().serialize(
                        Objects.requireNonNull(
                                MinecraftClientAudiences.of().asAdventure(SidebarTitle.getCurrentTitle()))).stripTrailing());

                LoggerFactory.getLogger(Accomplice.MOD_ID).info("ITEM: " + MiniMessage.miniMessage().serialize(
                        Objects.requireNonNull(
                                MinecraftClientAudiences.of().asAdventure(Minecraft.getInstance().player.getItemHeldByArm(
                                        HumanoidArm.RIGHT).getCustomName()))).stripTrailing());

                Messages.displayInfoMessage("Dumped the display info.");
                return 1;
            } catch (Exception e) {
                LoggerFactory.getLogger(Accomplice.MOD_ID).error("Something went wrong while dumping the display info.", e);
                Messages.displayErrorMessage("Something went wrong while dumping the display info.");
                return 1;
            }

        });
    }

}
