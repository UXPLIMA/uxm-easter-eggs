package com.uxplima.eggs.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record EggId(UUID value) {

    public EggId {
        Objects.requireNonNull(value, "value");
    }

    public static EggId random() {
        return new EggId(UUID.randomUUID());
    }

    public static Optional<EggId> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new EggId(UUID.fromString(raw.trim())));
        } catch (IllegalArgumentException notAUuid) {
            return Optional.empty();
        }
    }

    public String shortForm() {
        return value.toString().substring(0, 8);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
