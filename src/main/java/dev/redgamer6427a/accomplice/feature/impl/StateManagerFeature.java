package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import net.kyori.adventure.platform.modcommon.MinecraftClientAudiences;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class StateManagerFeature extends Feature {
    @SuppressWarnings("SpellCheckingInspection")
    @Override
    public void onReceiveChat(Component message) {

        if (MiniMessage.miniMessage().serialize(MinecraftClientAudiences.of().asAdventure(message)).strip().equals("<bold><green>» </green></bold><gray>Joined game: </gray><white><white>Murder Game</white></white><gray> by </gray><white>KabanFriends</white><gray>.")) {
            Accomplice.enable();
            return;
        }
        if (!Accomplice.isEnabled()) return;

        if (message.getString().startsWith("» Joined game:") || message.getString()
                                                                                  .equals("◆ Welcome back to DiamondFire! ◆")) {
            Accomplice.disable();
        } else if (MiniUtil.toMini(message).startsWith("<#BCFF4F>⏩</#BCFF4F> Starting the game with: ")) {
            Accomplice.statePlaying();
        } else if (MiniUtil.toMini(message).equals("<#BCFF4F>⏩</#BCFF4F><white> Vote for a map!")) {
            Accomplice.stateEnd();
        } else if (MiniUtil.toMini(message).startsWith("<#BCFF4F>⏩</#BCFF4F> The game is starting in <yellow>20</yellow> seconds!")) {
            Accomplice.stateStarting();
        }
    }

    @Override
    public void onSendCommand(String command) {
        if (!Accomplice.isEnabled()) return;

        if (List.of("s", "spawn", "hypercube:s", "hypercube:spawn").contains(command)) {
            Accomplice.disable();
        }
    }



    @Override
    protected boolean alwaysOn() {
        return true;
    }

    @Override
    public void onDisconnect() {
        Accomplice.disable();
    }

    @Override
    public void onSidebarTitleUpdate(@Nullable Component component) {
        if (component != null && component.getString().equals("Waiting")) {
            if (!Accomplice.getState().equals(GameState.WAITING)) {
                Accomplice.stateWaiting();
            }
        } else if (component != null && component.getString().endsWith("!")) {
            if (!Accomplice.getState().equals(GameState.END)) {
                Accomplice.stateEnd();
            }
        }

    }
}
