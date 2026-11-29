package dev.redgamer6427a.accomplice.model;

import lombok.Getter;

@Getter
public enum Role {
    INNOCENT(Team.CIVILIANS, 0, "#90FF3D"),
    DETECTIVE(Team.CIVILIANS, 2, "#73CDFF"),
    DOCTOR(Team.CIVILIANS, 0, "#FF61B5"),
    ACCOMPLICE(Team.CRIMINALS, 0, "#FF8A00"),
    TRAITOR(Team.CRIMINALS, 4, "#FF4242"),
    FIEND(Team.FIENDS, 0, "#8354CC"),
   // MINION(Team.FIENDS, 0, "#FCD53A")


    ;
    private final Team team;
    private final int startCoins;
    private final String color;

    Role(Team team, int startCoins, String color) {
        this.team = team;
        this.startCoins = startCoins;
        this.color = color;

    }

    public int intColor() {

        String hex = color;

        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() == 6) hex = "FF" + hex;
        return (int) Long.parseLong(hex, 16);
    }

    public static Role byColor(String color) {
        for (Role role : Role.values()) {
            if (role.color.equals(color) || role.color.equals("#" + color)) return role;
        }
        return null;
    }

}
