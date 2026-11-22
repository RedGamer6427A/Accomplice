package dev.redgamer6427a.accomplice.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.manager.RoundDataManager;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.Role;
import dev.redgamer6427a.accomplice.util.Messages;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.jetbrains.annotations.UnknownNullability;

import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

public class SetRoleCommand {


    @SuppressWarnings("SpellCheckingInspection")
    public static LiteralArgumentBuilder<FabricClientCommandSource> command() {
        return ClientCommands.literal("setrole")
                             .then(ClientCommands.argument("player", StringArgumentType.word())
                                                 .suggests((_, builder) -> {

                                                     Collection<String> playerNames = RoundDataManager.getCurrent()
                                                                                                      .getPlayers()
                                                                                                      .keySet();

                                                     for (String playerName : playerNames) {
                                                         builder.suggest(playerName);
                                                     }

                                                     builder.suggest("everyone");

                                                     return builder.buildFuture();
                                                 })
                                                 .then(ClientCommands.argument("role", StringArgumentType.word())
                                                                     .suggests((context, builder) -> {

                                                                         Collection<String> roles = Arrays.stream(
                                                                                                                  Role.values())
                                                                                                          .map(role -> role.name()
                                                                                                                           .toLowerCase(
                                                                                                                                   Locale.ROOT))
                                                                                                          .toList();

                                                                         for (String role : roles) {
                                                                             builder.suggest(role);
                                                                         }
                                                                         builder.suggest("unknown");
                                                                         return builder.buildFuture();
                                                                     })
                                                                     .executes(context -> {

                                                                         if (!Accomplice.isEnabled() || (Accomplice.getState() != GameState.PLAYING && Accomplice.getState() != GameState.END)) {
                                                                             Messages.displayErrorMessage(
                                                                                     "Not currently keeping track of "
                                                                                             + "roles!");
                                                                             return 0;
                                                                         }

                                                                         String player = StringArgumentType.getString(
                                                                                 context, "player");
                                                                         Role role;
                                                                         try {
                                                                             String roleString =
                                                                                     StringArgumentType.getString(
                                                                                     context, "role");


                                                                             roleString =
                                                                                     switch (roleString.toLowerCase(
                                                                                     Locale.ROOT)) {
                                                                                 case "det" -> "detective";
                                                                                 case "doc" -> "doctor";
                                                                                 case "t" -> "traitor";
                                                                                 case "acc" -> "accomplice";
                                                                                 case "inno" -> "innocent";
                                                                                 case "f" -> "fiend";
                                                                                 default -> roleString;
                                                                             };

                                                                             if (roleString.toLowerCase(Locale.ROOT)
                                                                                           .equals("unknown")) {
                                                                                 role = null;
                                                                             } else {
                                                                                 role = Role.valueOf(
                                                                                         roleString.toUpperCase(
                                                                                                 Locale.ROOT));
                                                                             }

                                                                         } catch (IllegalArgumentException e) {
                                                                             Messages.displayErrorMessage(
                                                                                     "Invalid role!");
                                                                             return 0;
                                                                         }


                                                                         if (player.equals("everyone")) {
                                                                             RoundDataManager.getCurrent()
                                                                                             .getPlayers()
                                                                                             .values()
                                                                                             .forEach(
                                                                                                     roundPlayer -> roundPlayer.setRole(
                                                                                                             role));
                                                                             success(role, player);
                                                                             return 1;
                                                                         }

                                                                         if (!RoundDataManager.getCurrent()
                                                                                              .getPlayers()
                                                                                              .containsKey(player)) {
                                                                             Messages.displayErrorMessage(
                                                                                     "Unknown player!");
                                                                             return 0;
                                                                         }

                                                                         RoundDataManager.getCurrent()
                                                                                         .getPlayers()
                                                                                         .get(player)
                                                                                         .setRole(role);
                                                                         success(role, player);
                                                                         return 1;
                                                                     })))

                ;

    }

    private static void success(Role role, String player) {
        if (role == null) {
            Messages.displayInfoMessage(
                    "Set " + player + "'s role to <#"+ MiniUtil.Colors.UNKNOWN_ROLE.str() +">unknown<white>.");
        } else {
            Messages.displayInfoMessage(
                    "Set " + player + "'s role to <" + role.getColor() + ">" + role.name()
                                                                                   .toLowerCase(
                                                                                           Locale.ROOT) + "<white>.");
        }
    }

    public static LiteralArgumentBuilder<FabricClientCommandSource> alias(
            @UnknownNullability LiteralCommandNode<FabricClientCommandSource> main) {
        return ClientCommands.literal("sr").executes(main.getCommand()).redirect(main);
    }

}
