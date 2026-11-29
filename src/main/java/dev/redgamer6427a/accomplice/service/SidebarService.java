package dev.redgamer6427a.accomplice.service;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.*;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class SidebarService {

    private final List<Consumer<Component>> listeners = new ArrayList<>();
    private final List<Consumer<Component>> singleListeners = new ArrayList<>();
    private Component current = null;

    public Component getCurrentTitle() {
        return current;
    }

    public void onTitleUpdate(Consumer<Component> listener) {
        listeners.add(listener);
    }

    public void onTitleUpdateSingle(Consumer<Component> listener) {
        singleListeners.add(listener);
    }


    public void handleTitleUpdate(@Nullable Component component) {
        if (Objects.equals(component, current)) return;

        current = component;
        listeners.forEach(componentConsumer -> componentConsumer.accept(component));

        singleListeners.forEach(componentConsumer -> componentConsumer.accept(component));
        singleListeners.clear();
    }

    public static List<Component> getSidebarLines() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return List.of();

        Scoreboard scoreboard = mc.level.getScoreboard();

        // team-colored sidebar takes priority, else plain sidebar
        Objective objective = null;
        PlayerTeam team = scoreboard.getPlayersTeam(mc.player.getScoreboardName());
        if (team != null) {
            DisplaySlot slot = DisplaySlot.SIDEBAR;
            objective = scoreboard.getDisplayObjective(slot);
        }
        if (objective == null) objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) return List.of();

        List<Component> lines = new ArrayList<>();
        lines.add(objective.getDisplayName()); // title

        scoreboard.listPlayerScores(objective)
                  .stream()
                  .filter(s -> !s.isHidden())
                  .sorted(Comparator.comparingInt(PlayerScoreEntry::value)
                                    .reversed()
                                    .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER))
                  .limit(15) // vanilla cap
                  .forEach(s -> {
                      PlayerTeam t = scoreboard.getPlayersTeam(s.owner());
                      lines.add(PlayerTeam.formatNameForTeam(t, s.ownerName())); // prefix + name + suffix
                  });

        return lines;
    }

}
