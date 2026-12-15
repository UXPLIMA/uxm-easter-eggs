package com.uxplima.eggs.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record MilestoneLadder(List<Milestone> milestones) {

    public static final MilestoneLadder EMPTY = new MilestoneLadder(List.of());

    public MilestoneLadder {
        Objects.requireNonNull(milestones, "milestones");
        List<Milestone> sorted = new ArrayList<>(milestones);
        sorted.sort(Comparator.comparingInt(Milestone::at));
        for (int index = 1; index < sorted.size(); index++) {
            if (sorted.get(index).at() == sorted.get(index - 1).at()) {
                throw new IllegalArgumentException("two milestones sit at the same count: "
                        + sorted.get(index).at());
            }
        }
        milestones = List.copyOf(sorted);
    }

    public List<Milestone> crossed(int before, int after) {
        if (after <= before) {
            return List.of();
        }
        List<Milestone> reached = new ArrayList<>();
        for (Milestone milestone : milestones) {
            if (milestone.at() > before && milestone.at() <= after) {
                reached.add(milestone);
            }
        }
        return List.copyOf(reached);
    }
}
