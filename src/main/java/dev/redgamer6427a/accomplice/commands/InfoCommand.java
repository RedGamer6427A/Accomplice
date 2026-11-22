package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.impl.VotingMenuFeature;
import dev.redgamer6427a.accomplice.manager.RoundDataManager;
import dev.redgamer6427a.accomplice.model.BodyStatus;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.MapData;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class InfoCommand {

    private static final Map<GameState, String> stateColors = Map.of(
            GameState.END, "purple", GameState.STARTING, "yellow", GameState.INACTIVE, "unknown_role", GameState.PLAYING,
            "green", GameState.WAITING, "pink"

    );

    public static LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return ClientCommands.literal("info").executes(context -> {

            try {
                Messages.displayInfoMessage("<gray><strikethrough>                  ");
                Messages.displayInfoMessage("Enabled: " + (Accomplice.isEnabled() ? "<green>true" : "<red>false"));
                Messages.displayInfoMessage(
                        "State: <" + stateColors.get(Accomplice.getState()) + ">" + Accomplice.getState());
                if (Accomplice.getState().equals(GameState.PLAYING) || Accomplice.getState().equals(GameState.END)) {
                    Messages.displayInfoMessage("");
                    Messages.displayInfoMessage("<u>Players:<reset> ");
                    Messages.displayInfoMessage("");
                    for (RoundPlayer rp : RoundDataManager.getCurrent().getPlayers().values()) {

                        String roleColor = rp.getRole() == null ? "<unknown_role>" : "<" + rp.getRole()
                                                                                             .getColor() + ">";

                        String deathIcon = rp.getBodyStatus() == BodyStatus.ALIVE ? MiniUtil.padding(
                                10) : (rp.getBodyStatus() == BodyStatus.FOUND ?
                                       "<!shadow><dark_red>☠" + MiniUtil.padding(
                                2) + "</dark_red></!shadow>" : "<!shadow" + "><gray" + ">☠" + MiniUtil.padding(
                                2) + "</gray" + "></!shadow>");

                        Messages.displayInfoMessage("<gray> -  " + deathIcon + roleColor + rp.getName());


                    }
                    Messages.displayInfoMessage("");
                }

                if (Accomplice.getState().equals(GameState.END)) {
                    Messages.displayInfoMessage("");
                    Messages.displayInfoMessage("<u>Maps:<reset> ");
                    Messages.displayInfoMessage("");

                    int longestName = 0;

                    for (MapData mapData : VotingMenuFeature.getData()) {
                        longestName = Math.max(Minecraft.getInstance().font.width(mapData.name()), longestName);

                    }

                    for (MapData mapData : VotingMenuFeature.getData()) {

                        String message = "<gray> -  ";
                        if (mapData.selected()) message += "<green>";
                        else message += "<white>";

                        message += "<hover:show_text:'<white>Made by "+ mapData.author()
                                                                                    .replace("&", "<gray>&<white>")
                                                                                    .replace(",", "<gray>,<white>")+"'>";

                        message += VotingMenuFeature.formatMapName(mapData);
                        message += "<reset>";
                        int nameLength = Minecraft.getInstance().font.width(mapData.name());

                        message += MiniUtil.padding(longestName - nameLength);

                        if (!mapData.isMapToken()) {
                            message += "  " + (mapData.voteCount != 0 ? "<white>" : "<gray>") + mapData.voteCount() + " <gray>vote" + (mapData.voteCount != 1 ? "s" : "");

                        } else {
                            message += "  <#D4AA2A>⧈ <#cccccc>Map Token";

                        }

                        Messages.displayInfoMessage(message);
                    }

                }

                Messages.displayInfoMessage("<gray><strikethrough>                  ");
                return 1;
            } catch (Exception e) {
                LoggerFactory.getLogger(Accomplice.MOD_ID).error("Something went wrong while dumping info.", e);
                Messages.displayErrorMessage("Something went wrong while dumping the current info.");
                return 1;
            }

        });
    }

}
