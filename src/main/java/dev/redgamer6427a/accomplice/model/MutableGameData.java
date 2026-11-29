package dev.redgamer6427a.accomplice.model;

import dev.redgamer6427a.accomplice.util.Messages;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public final class MutableGameData {
    private int id;
    private int time;
    private List<GameData.GameDataPlayer> players = new ArrayList<>();
    private @Nullable Long startedAt;
    private @Nullable Long endedAt;
    private Team winningTeam;

    public MutableGameData() {

    }

    public GameData toRecord() {
        Messages.displayDebugMessage("Game ID: " + id);
        Messages.displayDebugMessage("Time: " + time);
        Messages.displayDebugMessage("Started at: " + startedAt);
        Messages.displayDebugMessage("Ended at: " + endedAt);
        Messages.displayDebugMessage("Winning team: " + winningTeam);

        if (players != null) {
            Messages.displayDebugMessage("Players: ");
            for (GameData.GameDataPlayer player : players) {
                Messages.displayDebugMessage(player.prettyPrint());
            }
        }

        return new GameData(id, time, players, startedAt, endedAt, winningTeam);
    }


}
