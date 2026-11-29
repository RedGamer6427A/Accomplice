package dev.redgamer6427a.accomplice.service;


import dev.redgamer6427a.accomplice.model.Role;
import dev.redgamer6427a.accomplice.model.RoundPlayer;
import dev.redgamer6427a.accomplice.util.Messages;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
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
                players.get(roundPlayer.getName()).setBodyStatus(roundPlayer.getBodyStatus());
                Messages.displayDebugMessage("Setting " + roundPlayer.getName() + " to " + roundPlayer.getBodyStatus());
            }

            if (!players.containsKey(roundPlayer.getName())) {
                players.put(roundPlayer.getName(), roundPlayer);
            }
        }
    }


}
