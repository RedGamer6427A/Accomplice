package dev.redgamer6427a.accomplice.model;

import dev.redgamer6427a.accomplice.util.MiniUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record GameData(int id, int time, List<GameDataPlayer> players, @Nullable Long startedAt, @Nullable Long endedAt,
                       Team winningTeam) {

    public record GameDataPlayer(String name, Role role, @Nullable DeathCause deathCause, @Nullable String killer,
                                 BodyStatus bodyStatus) {

        public String prettyPrint() {
            String deathIcon = bodyStatus == BodyStatus.ALIVE ? MiniUtil.padding(
                    10) : (bodyStatus == BodyStatus.FOUND ? "<dark_red>☠" + MiniUtil.padding(
                    2) + "</dark_red>" : "<gray>☠" + MiniUtil.padding(2) + "</gray>");

            return deathIcon + " <" + (role != null ? role.getColor() : "#cccccc") + ">" + name + "<white> " + (deathCause != null ? deathCause.name() :
                    "") + (killer != null ? " <gray>by <white>" + killer : "");

        }

    }

}
