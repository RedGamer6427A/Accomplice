package dev.redgamer6427a.accomplice.model;

import dev.redgamer6427a.accomplice.util.MiniUtil;
import lombok.Getter;

public enum Team {

    CIVILIANS(MiniUtil.Colors.CIVILIAN),
    CRIMINALS(MiniUtil.Colors.EVIL),
    FIENDS(MiniUtil.Colors.FIEND);
    @Getter
    private final MiniUtil.Colors color;

    Team(MiniUtil.Colors color) {
        this.color = color;
    }
}
