package com.uxplima.eggs.domain;

import java.util.Objects;

public record Completion(Reward reward, boolean broadcast) {

    public static final Completion NOTHING = new Completion(Reward.NOTHING, false);

    public Completion {
        Objects.requireNonNull(reward, "reward");
    }
}
