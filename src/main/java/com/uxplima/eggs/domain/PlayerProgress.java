package com.uxplima.eggs.domain;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record PlayerProgress(UUID owner, Map<EggId, Instant> foundAt) {

    public PlayerProgress {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(foundAt, "foundAt");
        foundAt = Map.copyOf(foundAt);
    }

    public static PlayerProgress empty(UUID owner) {
        return new PlayerProgress(owner, Map.of());
    }

    public int foundCount() {
        return foundAt.size();
    }

    public boolean hasFound(EggId egg) {
        Objects.requireNonNull(egg, "egg");
        return foundAt.containsKey(egg);
    }

    public Optional<Instant> lastFound(EggId egg) {
        Objects.requireNonNull(egg, "egg");
        return Optional.ofNullable(foundAt.get(egg));
    }
}
