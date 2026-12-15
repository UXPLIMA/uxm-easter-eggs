package com.uxplima.eggs.application.port;

import java.util.List;
import java.util.Optional;

import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.EggTypeId;

public interface EggTypes {

    Optional<EggType> find(EggTypeId id);

    List<EggType> all();
}
