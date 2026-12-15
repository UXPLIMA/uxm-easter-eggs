package com.uxplima.eggs.domain;

import java.util.Objects;

public record Milestone(int at, Reward reward, boolean broadcast) {

    public Milestone {
        Objects.requireNonNull(reward, "reward");
        if (at < 1) {
            throw new IllegalArgumentException("a milestone must sit at one egg or more, got: " + at);
        }
    }
}
