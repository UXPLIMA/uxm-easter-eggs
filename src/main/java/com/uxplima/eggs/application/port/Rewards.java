package com.uxplima.eggs.application.port;

import java.util.UUID;

import com.uxplima.eggs.domain.Reward;

public interface Rewards {

    void grant(UUID player, Reward reward);
}
