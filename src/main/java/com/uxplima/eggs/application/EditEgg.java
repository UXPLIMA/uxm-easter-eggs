package com.uxplima.eggs.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggTypeId;

public final class EditEgg {

    public sealed interface Outcome {

        record Updated(EggPlacement placement) implements Outcome {}

        record Unknown(EggId id) implements Outcome {}

        record UnknownType(EggTypeId type) implements Outcome {}

        record Occupied(EggPlacement existing) implements Outcome {}
    }

    private final EggTypes types;
    private final EggPlacements placements;

    public EditEgg(EggTypes types, EggPlacements placements) {
        this.types = Objects.requireNonNull(types, "types");
        this.placements = Objects.requireNonNull(placements, "placements");
    }

    public Outcome setType(EggId id, EggTypeId type) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");

        Optional<EggPlacement> found = placements.byId(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        if (types.find(type).isEmpty()) {
            return new Outcome.UnknownType(type);
        }
        return write(new EggPlacement(id, type, found.get().position()));
    }

    public Outcome setPosition(EggId id, EggPosition position) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(position, "position");

        Optional<EggPlacement> found = placements.byId(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        Optional<EggPlacement> holder = placements.at(position);
        if (holder.isPresent() && !holder.get().id().equals(id)) {
            return new Outcome.Occupied(holder.get());
        }
        return write(new EggPlacement(id, found.get().type(), position));
    }

    private Outcome write(EggPlacement placement) {
        if (!placements.replace(placement)) {
            return placements
                    .at(placement.position())
                    .<Outcome>map(Outcome.Occupied::new)
                    .orElseGet(() -> new Outcome.Unknown(placement.id()));
        }
        return new Outcome.Updated(placement);
    }
}
