package com.uxplima.eggs.application.port;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.PlayerProgress;
import com.uxplima.eggs.domain.Standing;

public interface PlayerProgressStore {

    PlayerProgress of(UUID player);

    void record(UUID player, EggId egg, Instant when);

    void forget(EggId egg);

    List<Standing> top(int limit);

    void erase(UUID player);
}
