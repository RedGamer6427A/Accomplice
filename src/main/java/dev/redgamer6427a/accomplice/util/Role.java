package dev.redgamer6427a.accomplice.util;

import lombok.Getter;

@Getter
public enum Role {
    INNOCENT(Team.CIVILIANS, 0, "#90FF3D"),
    DETECTIVE(Team.CIVILIANS, 2, "#73CDFF"),
    DOCTOR(Team.CIVILIANS, 0, "#FF61B5"),
    ACCOMPLICE(Team.CRIMINALS, 0, "#FF8A00"),
    TRAITOR(Team.CRIMINALS, 4,"#FF4242"),
    FIEND(Team.FIENDS, 0, "#8354CC"),


    ;
    private final Team team;
    private final int startCoins;
    private final String color;

    Role(Team team, int startCoins, String color) {
        this.team = team;
        this.startCoins = startCoins;
        this.color = color;
    }
}
