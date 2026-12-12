package dev.redgamer6427a.accomplice.service;


import dev.redgamer6427a.accomplice.Accomplice;
import dev.redgamer6427a.accomplice.model.GameState;
import dev.redgamer6427a.accomplice.model.Role;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Getter
public class RoundDataService {

    private final Map<String, RoundPlayer> players = new HashMap<>();
    @Setter
    private Map<Role, Integer> roleCounts = new HashMap<>();
    @Setter
    @Getter
    private int gameID = -1;

    public Map<Role, Integer> getRemaining() {

        Map<Role, Integer> remaining = new HashMap<>(roleCounts);

        for (RoundPlayer pl : players.values()) {

            if (!pl.getBodyStatus().isDead()) continue;


            remaining.put(pl.getRole(), remaining.getOrDefault(pl.getRole(), 10000) - 1);

        }
        return remaining;
    }

    public void submitData(Map<String, RoundPlayer> roundPlayers) {

        Map<Role, Integer> remainingBegin = getRemaining();

        for (RoundPlayer roundPlayer : roundPlayers.values()) {
            if (players.containsKey(roundPlayer.getName()) && roundPlayer.getRole() != null && players.get(
                    roundPlayer.getName()).getRole() == null) {
                players.get(roundPlayer.getName()).setRole(roundPlayer.getRole());
                Messages.displayDebugMessage("Setting " + roundPlayer.getName() + " to " + roundPlayer.getRole());
            }
            if (players.containsKey(roundPlayer.getName()) && players.get(roundPlayer.getName())
                                                                     .getBodyStatus()
                                                                     .ordinal() < roundPlayer.getBodyStatus()
                                                                                             .ordinal()) {

                Messages.displayDebugMessage("Setting " + roundPlayer.getName() + " to " + roundPlayer.getBodyStatus());
                players.get(roundPlayer.getName()).setBodyStatus(roundPlayer.getBodyStatus());

            }

            if (!players.containsKey(roundPlayer.getName())) {
                players.put(roundPlayer.getName(), roundPlayer);
            }
        }

        Map<Role, Integer> remainingEnd = getRemaining();

        if (Accomplice.getState() != GameState.PLAYING) return;

        for (Map.Entry<Role, Integer> entry : remainingEnd.entrySet()) {
            if (entry.getValue() == 0 && remainingBegin.get(entry.getKey()) > 0) {
                if (roleCounts.getOrDefault(entry.getKey(), 0) == 1) {
                    Messages.displayInfoMessage("The <" + entry.getKey().getColor() + ">" + entry.getKey()
                                                                                                 .name()
                                                                                                 .toLowerCase(
                                                                                                         Locale.ROOT) + " <white>is dead.");
                } else {
                    Messages.displayInfoMessage("All <" + entry.getKey().getColor() + ">" + entry.getKey()
                                                                                                 .name()
                                                                                                 .toLowerCase(
                                                                                                         Locale.ROOT) + "s <white>are dead.");

                }
            }
        }

    }


}
