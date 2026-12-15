package com.uxplima.eggs.domain;

import java.util.Objects;

public record ParticleSpec(String particle, int count, double spread, double speed, double height) {

    public static final ParticleSpec NONE = new ParticleSpec("", 0, 0.0d, 0.0d, 0.0d);

    public ParticleSpec {
        Objects.requireNonNull(particle, "particle");
        if (count < 0) {
            throw new IllegalArgumentException("a particle count must not be negative, got: " + count);
        }
        if (spread < 0.0d) {
            throw new IllegalArgumentException("a particle spread must not be negative, got: " + spread);
        }
        if (speed < 0.0d) {
            throw new IllegalArgumentException("a particle speed must not be negative, got: " + speed);
        }
    }

    public boolean isVisible() {
        return !particle.isBlank() && count > 0;
    }
}
