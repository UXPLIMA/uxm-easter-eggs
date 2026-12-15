package com.uxplima.eggs.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.PlayerProgress;

public final class FindNearbyEggs {

    public record Hint(EggPlacement placement, double distance) {

        public Hint {
            Objects.requireNonNull(placement, "placement");
        }
    }

    private final EggPlacements placements;
    private final PlayerProgressStore progress;

    public FindNearbyEggs(EggPlacements placements, PlayerProgressStore progress) {
        this.placements = Objects.requireNonNull(placements, "placements");
        this.progress = Objects.requireNonNull(progress, "progress");
    }

    public List<EggPlacement> unfoundNear(UUID player, String world, double x, double y, double z, double radius) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(world, "world");

        List<EggPlacement> near = placements.near(world, x, y, z, radius);
        if (near.isEmpty()) {
            return List.of();
        }
        PlayerProgress found = progress.of(player);
        List<EggPlacement> unfound = new ArrayList<>(near.size());
        for (EggPlacement egg : near) {
            if (!found.hasFound(egg.id())) {
                unfound.add(egg);
            }
        }
        return List.copyOf(unfound);
    }

    public Optional<Hint> nearestUnfound(UUID player, String world, double x, double y, double z, double radius) {
        EggPlacement closest = null;
        double closestSquared = Double.MAX_VALUE;

        for (EggPlacement egg : unfoundNear(player, world, x, y, z, radius)) {
            double squared = egg.position().distanceSquaredTo(x, y, z);
            if (squared < closestSquared) {
                closestSquared = squared;
                closest = egg;
            }
        }
        return closest == null ? Optional.empty() : Optional.of(new Hint(closest, Math.sqrt(closestSquared)));
    }
}
