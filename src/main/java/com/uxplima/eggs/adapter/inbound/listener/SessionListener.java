package com.uxplima.eggs.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.eggs.application.RadarSwitch;

public final class SessionListener implements Listener {

    private final RadarSwitch radar;

    public SessionListener(RadarSwitch radar) {
        this.radar = Objects.requireNonNull(radar, "radar");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        radar.forget(event.getPlayer().getUniqueId());
    }
}
