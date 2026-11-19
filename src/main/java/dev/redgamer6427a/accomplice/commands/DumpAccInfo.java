package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.util.*;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class DumpAccInfo {

    private static final Map<GameState, String> stateColors = Map.of(
            GameState.END, "#8354CC",
            GameState.STARTING, "#93ff3e",
            GameState.INACTIVE, "#CCCCCC",
            GameState.PLAYING, "#FF61B5",
            GameState.WAITING, "#73CDFF"

    );

    public static LiteralArgumentBuilder<FabricClientCommandSource> command(){
        return ClientCommands.literal("dumpaccinfo").executes(context -> {

            try {
                Messages.displayInfoMessage("<gray><strikethrough>                  ");
                Messages.displayInfoMessage("Enabled: "+(Accomplice.isEnabled() ? "<#93ff3e>true" : "<#ff4242>false"));
                Messages.displayInfoMessage("State: <"+stateColors.get(Accomplice.getState())+">"+Accomplice.getState());
                if (Accomplice.getState().equals(GameState.PLAYING) || Accomplice.getState().equals(GameState.END)) {
                    Messages.displayInfoMessage("");
                    Messages.displayInfoMessage("<u>Players:<reset> ");
                    Messages.displayInfoMessage("");
                    for (RoundPlayer rp : RoundDataManager.getCurrent().getPlayers().values()) {

                        String roleColor = rp.getRole() == null ? "<#cccccc>" : "<"+rp.getRole().getColor()+">";
                        String deathIcon = rp.getBodyStatus() == BodyStatus.ALIVE ? "<bold>\u200C\u200C\u200C\u200C\u200C\u200C\u200C\u200C\u200C\u200C</bold>" : (rp.getBodyStatus() == BodyStatus.FOUND ? "<!shadow><dark_red>☠<bold>\u200C\u200C</bold></dark_red></!shadow>" : "<!shadow><gray>☠<bold>\u200C\u200C</bold></gray></!shadow>" );

                        Messages.displayInfoMessage("<gray> -  "+deathIcon +  roleColor+ rp.getName());


                    }
                    Messages.displayInfoMessage("");
                }
                Messages.displayInfoMessage("<gray><strikethrough>                  ");

                Accomplice.stateEnd();



                return 1;
            } catch (Exception e) {
                LoggerFactory.getLogger(Accomplice.MOD_ID).error("Something went wrong while dumping info.", e);
                Messages.displayErrorMessage("Something went wrong while dumping the current info.");
                return 1;
            }

        });
    }

}
