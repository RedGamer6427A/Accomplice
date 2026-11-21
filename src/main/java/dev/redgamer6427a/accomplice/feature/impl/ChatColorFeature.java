package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.manager.RoundDataManager;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.Role;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import dev.redgamer6427a.accomplice.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.network.chat.Component;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ChatColorFeature extends Feature {


    private static final String COLOR_ALIVE_ARROW = "#397ACC";
    private static final String COLOR_ALIVE_NAME = "#C4DEFF";
    private static final String COLOR_ALIVE_TEXT = "white";
    private static final String COLOR_DEAD_ARROW = "dark_gray";
    private static final String COLOR_DEAD_NAME = "#959595";
    private static final String COLOR_DEAD_TEXT = "#D4D4D4";
    private static final Pattern PATTERN_ALIVE = chatPattern(COLOR_ALIVE_ARROW, COLOR_ALIVE_NAME, COLOR_ALIVE_TEXT);
    private static final Pattern PATTERN_DEAD = chatPattern(COLOR_DEAD_ARROW, COLOR_DEAD_NAME, COLOR_DEAD_TEXT);

    public static Pattern chatPattern(String arrowColor, String nameColor, String textColor) {
        return Pattern.compile(
                Utilities.parameterize(
                        "<{}>⏵</{}> <{}>([^<]+)<{}><gray>:</gray><{}> ", arrowColor, arrowColor, nameColor, nameColor,
                        textColor
                ));
    }

    private static String lowerColorAlive(String color) {
        // dont question these constants.
        return Utilities.shiftHsv(color, -0.09, 0.4892, -0.20);
    }

    private static String lowerColorDead(String color) {
        return Utilities.shiftHsv(color, 0, 0, -0.2510);
    }

    private static Role roleOf(String name) {
        RoundPlayer player = RoundDataManager.getCurrent().getPlayers().get(name);
        return player == null ? null : player.getRole();
    }

    @Override
    protected Set<GameState> enabledIn() {
        return Set.of(GameState.END, GameState.PLAYING);
    }

    @Override
    public Component onEditChat(Component message) {
        String mini = MiniUtil.toMini(message);

        Matcher m = PATTERN_ALIVE.matcher(mini);
        if (m.lookingAt()) {
            String name = m.group(1);
            Role role = roleOf(name);
            if (role == null) return message;

            String color = role.getColor();
            String arrowColor = lowerColorAlive(color);

            String prefix = Utilities.parameterize(
                    "<{}>⏵</{}> <{}>{}</{}><gray>:</gray><{}> ", arrowColor, arrowColor, color,
                    name, color, COLOR_ALIVE_TEXT
            );
            return MiniUtil.fromMini(prefix + mini.substring(m.end()));
        }

        m = PATTERN_DEAD.matcher(mini);
        if (m.lookingAt()) {
            String name = m.group(1);
            Role role = roleOf(name);
            if (role == null) return message;

            String arrowColor = lowerColorDead(role.getColor());

            String prefix = Utilities.parameterize(
                    "<{}>⏵</{}> <{}>{}<{}><gray>:</gray><{}> ", arrowColor, arrowColor, COLOR_DEAD_NAME, name, COLOR_DEAD_NAME,
                    COLOR_DEAD_TEXT
            );
            return MiniUtil.fromMini(prefix + mini.substring(m.end()));
        }

        return message;
    }

}
