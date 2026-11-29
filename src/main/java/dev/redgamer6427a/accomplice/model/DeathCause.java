package dev.redgamer6427a.accomplice.model;

import lombok.Getter;

import java.util.regex.Pattern;

public enum DeathCause {

    GRENADE(Pattern.compile("[A-Za-z0-9_]+ was blown up by ([A-Za-z0-9_]+)s grenade"), true),
    TNT(Pattern.compile("[A-Za-z0-9_]+ was exploded by ([A-Za-z0-9_]+)s TNT"), true),
    HIT_INTO_EXPLOSION(Pattern.compile("[A-Za-z0-9_]+ was hit into an explosion by ([A-Za-z0-9_]+)"), true),
    POISON(Pattern.compile("kit.self.unknown"), true),
    ABYSS(Pattern.compile("[A-Za-z0-9_]+ fell into the abyss"), false),
    UNKNOWN(null, false),
    HIT(Pattern.compile("[A-Za-z0-9_]+ was killed by ([A-Za-z0-9_]+)"), true),
    BOW(Pattern.compile("[A-Za-z0-9_]+ was shot by ([A-Za-z0-9_]+)"), true),
    ERROR(Pattern.compile("0"), false),
    BACKSTAB(Pattern.compile("[A-Za-z0-9_]+ was backstabbed by ([A-Za-z0-9_]+)"), true),
    PUSHED_INTO_ABYSS(Pattern.compile("[A-Za-z0-9_]+ was hit into the abyss by ([A-Za-z0-9_]+)"), true),
    SUFFOCATION(Pattern.compile("suffocation.self.unknown"), false),
    DISCONNECT(Pattern.compile("[A-Za-z0-9_]+ died"), false),
    SELF_EXPLODE(Pattern.compile("[A-Za-z0-9_]+ blew themselves up"), false),
    FALL_DAMAGE(Pattern.compile("[A-Za-z0-9_]+ fell too far"), false),
    PUSHED_FALL_DAMAGE(Pattern.compile("[A-Za-z0-9_]+ was pushed off a cliff by ([A-Za-z0-9_]+)"), true),
    SELF_BOW(Pattern.compile("[A-Za-z0-9_]+ shot themselves"), false),
    ;

    @Getter
    private final Pattern pattern;
    @Getter
    private final boolean isKill;

    DeathCause(Pattern pattern, boolean hasKiller) {
        this.pattern = pattern;
        this.isKill = hasKiller;
    }
}
