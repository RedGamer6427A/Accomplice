package dev.redgamer6427a.accomplice.feature.impl;

import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.feature.core.Feature;
import dev.redgamer6427a.accomplice.util.*;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DisplayParserFeature extends Feature {

    private static final String COLOR_UNKNOWN = "#CCCCCC";

    private static final Pattern UNDISCOVERED = Pattern.compile("<!shadow><gray>☠<bold></bold></gray></!shadow><head:[^/]*/><bold></bold><([^>]+)>([^<\\s]+)");
    private static final Pattern FOUND = Pattern.compile("<!shadow><dark_red>☠<bold></bold></dark_red></!shadow><head:[^/]*/><bold></bold><([^>]+)>([^<\\s]+)");
    private static final Pattern ALIVE = Pattern.compile("<bold></bold><head:[^/]*/><bold></bold><([^>]+)>([^<\\s]+)");
    private static final Pattern DOCTOR_HEAL = Pattern.compile("<red>❤</red> Healed by <yellow>([^<\\s]+)</yellow>!");

    @Override
    public void onTabListUpdate(Component component) {

        if (!Accomplice.isEnabled()) return;
        String miniMessage = MiniUtil.toMini(component);
        miniMessage = miniMessage.replace("\u200C", "");




        Matcher matcherUndiscovered = UNDISCOVERED.matcher(miniMessage);
        Matcher matcherFound = FOUND.matcher(miniMessage);
        Matcher matcherAlive = ALIVE.matcher(miniMessage);

        Map<String, RoundPlayer> data = new HashMap<>();

        undiscovered:
        while (matcherUndiscovered.find()) {
            String color = matcherUndiscovered.group(1);
            String name = matcherUndiscovered.group(2);

            for (Role role : Role.values()) {
                if (role.getColor().toLowerCase(Locale.ROOT).equals(color.toLowerCase(Locale.ROOT))) {
                    data.put(name, new RoundPlayer(name, role, BodyStatus.UNDISCOVERED));
                    continue undiscovered;
                }
            }

            data.put(name, new RoundPlayer(name, null, BodyStatus.UNDISCOVERED));

        }

        found:
        while (matcherFound.find()) {
            String color = matcherFound.group(1);
            String name = matcherFound.group(2);

            for (Role role : Role.values()) {
                if (role.getColor().toLowerCase(Locale.ROOT).equals(color.toLowerCase(Locale.ROOT))) {
                    data.put(name, new RoundPlayer(name, role, BodyStatus.FOUND));
                    continue found;
                }
            }

            data.put(name, new RoundPlayer(name, null, BodyStatus.FOUND));

        }

        alive:
        while (matcherAlive.find()) {
            String color = matcherAlive.group(1);
            String name = matcherAlive.group(2);

            for (Role role : Role.values()) {
                if (role.getColor().toLowerCase(Locale.ROOT).equals(color.toLowerCase(Locale.ROOT))) {
                    data.put(name, new RoundPlayer(name, role, BodyStatus.ALIVE));
                    continue alive;
                }
            }

            data.put(name, new RoundPlayer(name, null, BodyStatus.ALIVE));

        }
/*
        for (RoundPlayer p : data.values()) {
            Messages.displayDebugMessage("| "+p.getName()+" is a(n) <"+p.getBodyStatus().getColor()+">" +p.getBodyStatus() + " <"+(p.getRole() == null ? "#CCCCCC" : p.getRole().getColor())+">"+ (p.getRole() == null ? "UNKNOWN" : p.getRole()));
        }
*/
        RoundDataManager.getCurrent().submitData(data);

        Map<Role, Pattern> patterns = new EnumMap<>(Role.class);

        for (Role role : Role.values()) {
            String color = Pattern.quote(role.getColor());
            String name = properCase(role.name());

            Pattern p = Pattern.compile(
                    "<" + color + ">█<bold>\\p{Cf}*</bold></" + color + ">(\\d+) " + name + "s?",
                    Pattern.CASE_INSENSITIVE
            );
            patterns.put(role, p);
        }

        Map<Role, Integer> counts = new EnumMap<>(Role.class);
        for (var e : patterns.entrySet()) {
            Matcher m = e.getValue().matcher(miniMessage);
            if (m.find()) counts.put(e.getKey(), Integer.parseInt(m.group(1)));
        }
        RoundDataManager.getCurrent().setRoleCounts(counts);


    }

    public static String properCase(String s) {
        return Utilities.properCase(s);
    }

//    @Override
//    public void onPlayerLeave(String name) {
//
//        if (!Accomplice.isEnabled() || !Accomplice.getState().equals(GameState.PLAYING)) return;
//
//        if (RoundDataManager.getCurrent().getPlayers().get(name) != null && RoundDataManager.getCurrent().getPlayers().get(name).getBodyStatus() == BodyStatus.ALIVE) {
//            Messages.displayInfoMessage(name+ " left.");
//            RoundDataManager.getCurrent().getPlayers().get(name).setBodyStatus(BodyStatus.UNDISCOVERED);
//
//        } else {
//            Messages.displayDebugMessage(name+ " left. (irrelevant)");
//        }
//
//    }

    @Override
    public void onActionBar(Component message) {
        if (!Accomplice.isEnabled()) return;

        Matcher m = DOCTOR_HEAL.matcher(MiniUtil.toMini(message));
        if (m.lookingAt()) {
            String name = m.group(1);
            RoundDataManager.getCurrent().submitData(Map.of(name, new RoundPlayer(name, Role.DOCTOR, BodyStatus.ALIVE)));
        }

    }
}
