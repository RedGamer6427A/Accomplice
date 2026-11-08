package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.MiniUtil;
import dev.redgamer6427a.accomplice.util.Role;
import dev.redgamer6427a.accomplice.util.RoundDataManager;
import net.minecraft.network.chat.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatColorFeature extends Feature {


    private static String q(String s) {
        return Pattern.quote(s);
    }

    public static Pattern entry(String arrow, String name, String text) {
        return Pattern.compile(
                "<" + arrow + ">⏵</" + arrow + "> " + "<" + name + ">([^<]+)<" + name + ">" + "<gray>:</gray><" + text + "> ");
    }

    private static String lowerColorAlive(String color) {
        return shiftHsv(color, -0.09, 0.4892, -0.20);

    }

    private static String lowerColorDead(String color) {
        return shiftHsv(color, 0, 0, -0.2510);
    }

    public static String shiftHsv(String hex, double dh, double ds, double dv) {
        int rgb = Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
        double r = ((rgb >> 16) & 0xFF) / 255.0;
        double g = ((rgb >> 8) & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;

        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double d = max - min;

        double h;
        if (d == 0) h = 0;
        else if (max == r) h = 60 * (((g - b) / d) % 6);
        else if (max == g) h = 60 * ((b - r) / d + 2);
        else h = 60 * ((r - g) / d + 4);
        if (h < 0) h += 360;
        double s = max == 0 ? 0 : d / max;
        double v = max;

        h = ((h + dh) % 360 + 360) % 360;
        s = Math.clamp(s + ds, 0, 1);
        v = Math.clamp(v + dv, 0, 1);

        double c = v * s;
        double x = c * (1 - Math.abs((h / 60) % 2 - 1));
        double m = v - c;
        double r1, g1, b1;
        switch ((int) (h / 60)) {
            case 0:
                r1 = c;
                g1 = x;
                b1 = 0;
                break;
            case 1:
                r1 = x;
                g1 = c;
                b1 = 0;
                break;
            case 2:
                r1 = 0;
                g1 = c;
                b1 = x;
                break;
            case 3:
                r1 = 0;
                g1 = x;
                b1 = c;
                break;
            case 4:
                r1 = x;
                g1 = 0;
                b1 = c;
                break;
            default:
                r1 = c;
                g1 = 0;
                b1 = x;
                break;
        }

        return String.format(
                "#%02X%02X%02X", Math.round((r1 + m) * 255), Math.round((g1 + m) * 255),
                Math.round((b1 + m) * 255)
        );
    }

    private static final String ALIVE_ARROW = "#397ACC";
    private static final String ALIVE_NAME  = "#C4DEFF";
    private static final String ALIVE_TEXT  = "white";
    private static final String DEAD_ARROW  = "dark_gray";
    private static final String DEAD_NAME   = "#959595";
    private static final String DEAD_TEXT   = "#D4D4D4";

    private static final Pattern ALIVE = entry(ALIVE_ARROW, ALIVE_NAME, ALIVE_TEXT);
    private static final Pattern DEAD  = entry(DEAD_ARROW, DEAD_NAME, DEAD_TEXT);


    @Override
    public Component onEditChat(Component message) {
        if (!Accomplice.isEnabled()) return message;
        String mini = MiniUtil.toMini(message);

        Matcher m = ALIVE.matcher(mini);
        if (m.lookingAt()) {
            String name = m.group(1);
            Role role = roleOf(name);
            if (role == null) return message;

            String color = role.getColor();
            String arrow = lowerColorAlive(color);

            String prefix = "<" + arrow + ">⏵</" + arrow + "> "
                    + "<" + color + ">" + name + "</" + color + ">"
                    + "<gray>:</gray><" + ALIVE_TEXT + "> ";
            return MiniUtil.fromMini(prefix + mini.substring(m.end()));
        }

        m = DEAD.matcher(mini);
        if (m.lookingAt()) {
            String name = m.group(1);
            Role role = roleOf(name);
            if (role == null) return message;

            String arrow = lowerColorDead(role.getColor());

            String prefix = "<" + arrow + ">⏵</" + arrow + "> "
                    + "<" + DEAD_NAME + ">" + name + "<" + DEAD_NAME + ">"
                    + "<gray>:</gray><" + DEAD_TEXT + "> ";
            return MiniUtil.fromMini(prefix + mini.substring(m.end()));
        }

        return message;
    }
    private static Role roleOf(String name) {
        var player = RoundDataManager.getCurrent().getPlayers().get(name);
        return player == null ? null : player.getRole();
    }
}
