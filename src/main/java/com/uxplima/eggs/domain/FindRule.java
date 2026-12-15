package com.uxplima.eggs.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class FindRule {

    private FindRule() {}

    public static FindVerdict decide(EggType type, Optional<Instant> lastFound, Instant now) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(lastFound, "lastFound");
        Objects.requireNonNull(now, "now");

        if (lastFound.isEmpty()) {
            return FindVerdict.FirstFind.INSTANCE;
        }
        Optional<Duration> cooldown = type.cooldown();
        if (cooldown.isEmpty()) {
            return FindVerdict.AlreadyFound.INSTANCE;
        }

        Instant ready = lastFound.get().plus(cooldown.get());
        if (!now.isBefore(ready)) {
            return FindVerdict.RepeatFind.INSTANCE;
        }
        return new FindVerdict.Cooling(Duration.between(now, ready));
    }
}
