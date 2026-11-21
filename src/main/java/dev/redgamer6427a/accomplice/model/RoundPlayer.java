package dev.redgamer6427a.accomplice.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoundPlayer {

    private final String name;
    private Role role;

    private BodyStatus bodyStatus;

    public RoundPlayer(String name, Role role, BodyStatus bodyStatus) {
        this.name = name;
        this.role = role;
        this.bodyStatus = bodyStatus;
    }
}
