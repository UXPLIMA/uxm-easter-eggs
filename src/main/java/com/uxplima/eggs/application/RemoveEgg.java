package com.uxplima.eggs.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;

public final class RemoveEgg {

    public sealed interface Outcome {

        record Removed(EggPlacement placement) implements Outcome {}

        record NotFound() implements Outcome {
            public static final NotFound INSTANCE = new NotFound();
        }
    }

    private final EggPlacements placements;
    private final PlayerProgressStore progress;

    public RemoveEgg(EggPlacements placements, PlayerProgressStore progress) {
        this.placements = Objects.requireNonNull(placements, "placements");
        this.progress = Objects.requireNonNull(progress, "progress");
    }

    public Outcome byId(EggId id) {
        Objects.requireNonNull(id, "id");
        return finish(placements.remove(id));
    }

    public Outcome at(EggPosition position) {
        Objects.requireNonNull(position, "position");
        Optional<EggPlacement> standing = placements.at(position);
        if (standing.isEmpty()) {
            return Outcome.NotFound.INSTANCE;
        }
        return finish(placements.remove(standing.get().id()));
    }

    private Outcome finish(Optional<EggPlacement> removed) {
        if (removed.isEmpty()) {
            return Outcome.NotFound.INSTANCE;
        }
        progress.forget(removed.get().id());
        return new Outcome.Removed(removed.get());
    }
}
