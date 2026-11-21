package dev.redgamer6427a.accomplice.model;

import lombok.Getter;

@Getter
public enum BodyStatus {

    ALIVE(false, "green"),
    UNDISCOVERED(true, "gray"),
    FOUND(true, "dark_red");

    private final boolean dead;
    private final String color;
    BodyStatus(boolean dead, String color) {
        this.dead = dead;
        this.color = color;
    }
}
