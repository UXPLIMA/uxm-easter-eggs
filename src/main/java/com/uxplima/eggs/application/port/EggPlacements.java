package com.uxplima.eggs.application.port;

import java.util.List;
import java.util.Optional;

import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggTypeId;

public interface EggPlacements {

    List<EggPlacement> all();

    List<EggPlacement> ofType(EggTypeId type);

    int total();

    Optional<EggPlacement> byId(EggId id);

    Optional<EggPlacement> at(EggPosition position);

    List<EggPlacement> near(String world, double x, double y, double z, double radius);

    boolean add(EggPlacement placement);

    boolean replace(EggPlacement placement);

    Optional<EggPlacement> remove(EggId id);
}
