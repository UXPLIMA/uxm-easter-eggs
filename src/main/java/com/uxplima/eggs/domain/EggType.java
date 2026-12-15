package com.uxplima.eggs.domain;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record EggType(
        EggTypeId id,
        String displayName,
        String texture,
        String icon,
        Optional<Duration> cooldown,
        Reward reward,
        ParticleSpec particle,
        List<String> effects) {

    public EggType {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(texture, "texture");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(cooldown, "cooldown");
        Objects.requireNonNull(reward, "reward");
        Objects.requireNonNull(particle, "particle");
        effects = List.copyOf(Objects.requireNonNull(effects, "effects"));
        cooldown.ifPresent(wait -> {
            if (wait.isZero() || wait.isNegative()) {
                throw new IllegalArgumentException("a cooldown must be positive, got: " + wait);
            }
        });
    }

    public EggType(
            EggTypeId id,
            String displayName,
            String texture,
            Optional<Duration> cooldown,
            Reward reward,
            ParticleSpec particle,
            List<String> effects) {
        this(id, displayName, texture, "", cooldown, reward, particle, effects);
    }

    public boolean repeats() {
        return cooldown.isPresent();
    }
}
