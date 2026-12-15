package com.uxplima.eggs.domain;

import java.util.Objects;

public record EggPlacement(EggId id, EggTypeId type, EggPosition position) {

    public EggPlacement {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");
    }

    public static EggPlacement of(EggTypeId type, EggPosition position) {
        return new EggPlacement(EggId.random(), type, position);
    }
}
