package com.uxplima.eggs.application;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RadarSwitch {

    private final boolean onByDefault;
    private final Set<UUID> flipped = ConcurrentHashMap.newKeySet();

    public RadarSwitch(boolean onByDefault) {
        this.onByDefault = onByDefault;
    }

    public boolean isOn(UUID player) {
        return flipped.contains(player) != onByDefault;
    }

    public boolean toggle(UUID player) {
        if (!flipped.add(player)) {
            flipped.remove(player);
        }
        return isOn(player);
    }

    public void forget(UUID player) {
        flipped.remove(player);
    }
}
