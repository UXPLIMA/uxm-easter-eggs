package com.uxplima.eggs.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggTypeId;

public final class PlaceEgg {

    public sealed interface Outcome {

        record Placed(EggPlacement placement) implements Outcome {}

        record UnknownType(EggTypeId type) implements Outcome {}

        record Occupied(EggPlacement existing) implements Outcome {}
    }

    private final EggTypes types;
    private final EggPlacements placements;

    public PlaceEgg(EggTypes types, EggPlacements placements) {
        this.types = Objects.requireNonNull(types, "types");
        this.placements = Objects.requireNonNull(placements, "placements");
    }

    public Outcome run(EggTypeId type, EggPosition position) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");

        if (types.find(type).isEmpty()) {
            return new Outcome.UnknownType(type);
        }
        Optional<EggPlacement> existing = placements.at(position);
        if (existing.isPresent()) {
            return new Outcome.Occupied(existing.get());
        }

        EggPlacement placement = EggPlacement.of(type, position);
        if (!placements.add(placement)) {
            return placements
                    .at(position)
                    .<Outcome>map(Outcome.Occupied::new)
                    .orElseGet(() -> new Outcome.Placed(placement));
        }
        return new Outcome.Placed(placement);
    }
}
