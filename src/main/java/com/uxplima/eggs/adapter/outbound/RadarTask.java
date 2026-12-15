package com.uxplima.eggs.adapter.outbound;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.eggs.application.FindNearbyEggs;
import com.uxplima.eggs.application.RadarSwitch;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class RadarTask implements AutoCloseable {

    private final Server server;
    private final Scheduler scheduler;
    private final FindNearbyEggs nearby;
    private final RadarSwitch radar;
    private final Messages messages;
    private final Supplier<PluginSettings.Radar> settings;

    private volatile Duration period;
    private volatile TaskHandle task;

    public RadarTask(
            Server server,
            Scheduler scheduler,
            FindNearbyEggs nearby,
            RadarSwitch radar,
            Messages messages,
            Supplier<PluginSettings.Radar> settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.nearby = Objects.requireNonNull(nearby, "nearby");
        this.radar = Objects.requireNonNull(radar, "radar");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.period = settings.get().interval();
        this.task = schedule(period);
    }

    public void reload() {
        Duration wanted = settings.get().interval();
        if (wanted.equals(period)) {
            return;
        }
        task.cancel();
        period = wanted;
        task = schedule(wanted);
    }

    @Override
    public void close() {
        task.cancel();
    }

    private TaskHandle schedule(Duration interval) {
        return scheduler.globalTimer(interval, interval, handle -> wake());
    }

    private void wake() {
        PluginSettings.Radar current = settings.get();
        for (Player player : server.getOnlinePlayers()) {
            if (radar.isOn(player.getUniqueId())) {
                scheduler.entity(player, () -> hint(player, current));
            }
        }
    }

    private void hint(Player player, PluginSettings.Radar current) {
        Optional<FindNearbyEggs.Hint> nearest = nearby.nearestUnfound(
                player.getUniqueId(),
                player.getWorld().getName(),
                player.getX(),
                player.getY(),
                player.getZ(),
                current.radius());
        if (nearest.isEmpty()) {
            return;
        }

        long blocks = Math.round(nearest.get().distance());
        Component line = messages.render(player, Keys.RADAR_HINT, Text.placeholder("distance", String.valueOf(blocks)));
        if (current.actionBar()) {
            player.sendActionBar(line);
            return;
        }
        player.sendMessage(line);
    }
}
