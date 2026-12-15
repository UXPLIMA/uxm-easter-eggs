package com.uxplima.eggs.domain;

import java.util.Objects;

public record EggRules(MilestoneLadder milestones, Completion completion) {

    public static final EggRules NOTHING = new EggRules(MilestoneLadder.EMPTY, Completion.NOTHING);

    public EggRules {
        Objects.requireNonNull(milestones, "milestones");
        Objects.requireNonNull(completion, "completion");
    }
}
