package com.uxplima.eggs.domain;

import java.util.Objects;
import java.util.UUID;

public record Standing(UUID player, int found) implements Comparable<Standing> {

    public Standing {
        Objects.requireNonNull(player, "player");
        if (found < 0) {
            throw new IllegalArgumentException("a found count must not be negative, got: " + found);
        }
    }

    @Override
    public int compareTo(Standing other) {
        int byFound = Integer.compare(other.found, found);
        return byFound != 0 ? byFound : player.compareTo(other.player);
    }
}
