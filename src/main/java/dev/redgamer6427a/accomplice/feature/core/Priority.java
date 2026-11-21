package dev.redgamer6427a.accomplice.feature.core;

import lombok.Getter;

public enum Priority {
    VERY_LOW,
    LOW,
    NORMAL,
    HIGH,
    VERY_HIGH,
    ;
    @Getter
    private final int number;
    Priority() {
        this.number = ordinal() * -1;
    }
}
