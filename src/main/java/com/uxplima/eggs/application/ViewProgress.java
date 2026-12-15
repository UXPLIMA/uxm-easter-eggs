package com.uxplima.eggs.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.PlayerProgress;

public final class ViewProgress {

    public record Snapshot(int found, int total, int percent, boolean complete) {

        public Snapshot {
            if (found < 0 || total < 0) {
                throw new IllegalArgumentException("a count must not be negative");
            }
        }
    }

    public record ByType(EggType type, int found, int total) {

        public ByType {
            Objects.requireNonNull(type, "type");
        }

        public boolean complete() {
            return total > 0 && found >= total;
        }
    }

    private final EggPlacements placements;
    private final PlayerProgressStore progress;
    private final EggTypes types;

    public ViewProgress(EggPlacements placements, PlayerProgressStore progress, EggTypes types) {
        this.placements = Objects.requireNonNull(placements, "placements");
        this.progress = Objects.requireNonNull(progress, "progress");
        this.types = Objects.requireNonNull(types, "types");
    }

    public Snapshot of(UUID player) {
        Objects.requireNonNull(player, "player");
        int total = placements.total();
        int found = countFound(progress.of(player), placements.all());
        return new Snapshot(found, total, percentOf(found, total), total > 0 && found >= total);
    }

    public List<ByType> byType(UUID player) {
        Objects.requireNonNull(player, "player");
        PlayerProgress found = progress.of(player);
        List<ByType> rows = new ArrayList<>();
        for (EggType type : types.all()) {
            List<EggPlacement> ofType = placements.ofType(type.id());
            rows.add(new ByType(type, countFound(found, ofType), ofType.size()));
        }
        return List.copyOf(rows);
    }

    public static int percentOf(int found, int total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.min(100L, (long) found * 100L / total);
    }

    private static int countFound(PlayerProgress progress, List<EggPlacement> among) {
        int found = 0;
        for (EggPlacement egg : among) {
            if (progress.hasFound(egg.id())) {
                found++;
            }
        }
        return found;
    }
}
