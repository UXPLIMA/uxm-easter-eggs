package com.uxplima.eggs.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggPlacement;
import org.jspecify.annotations.Nullable;

public final class EggArguments {

    private final EggPlacements placements;

    public EggArguments(EggPlacements placements) {
        this.placements = Objects.requireNonNull(placements, "placements");
    }

    public Optional<EggPlacement> resolve(String typed) {
        Objects.requireNonNull(typed, "typed");
        String wanted = typed.trim().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return Optional.empty();
        }

        Optional<EggPlacement> exact = EggId.parse(wanted).flatMap(placements::byId);
        if (exact.isPresent()) {
            return exact;
        }

        @Nullable EggPlacement only = null;
        for (EggPlacement placement : placements.all()) {
            if (placement.id().toString().startsWith(wanted)) {
                if (only != null) {
                    return Optional.empty();
                }
                only = placement;
            }
        }
        return Optional.ofNullable(only);
    }
}
