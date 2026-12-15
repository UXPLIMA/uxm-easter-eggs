package com.uxplima.eggs.adapter.outbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.eggs.application.FindNearbyEggs;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.ParticleSpec;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import org.slf4j.Logger;

public final class IdleParticleTask implements AutoCloseable {

    private final Server server;
    private final Scheduler scheduler;
    private final FindNearbyEggs nearby;
    private final EggTypes types;
    private final Supplier<PluginSettings.Particles> settings;
    private final Logger logger;

    private final Set<String> unreadable = ConcurrentHashMap.newKeySet();
    private final Set<String> reported = ConcurrentHashMap.newKeySet();

    private volatile Duration period;
    private volatile TaskHandle task;

    public IdleParticleTask(
            Server server,
            Scheduler scheduler,
            FindNearbyEggs nearby,
            EggTypes types,
            Supplier<PluginSettings.Particles> settings,
            Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.nearby = Objects.requireNonNull(nearby, "nearby");
        this.types = Objects.requireNonNull(types, "types");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.logger = Objects.requireNonNull(logger, "logger");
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
        PluginSettings.Particles current = settings.get();
        for (Player player : server.getOnlinePlayers()) {
            scheduler.entity(player, () -> draw(player, current));
        }
    }

    private void draw(Player player, PluginSettings.Particles current) {
        World world = player.getWorld();
        List<EggPlacement> unfound = nearby.unfoundNear(
                player.getUniqueId(), world.getName(), player.getX(), player.getY(), player.getZ(), current.radius());
        if (unfound.isEmpty()) {
            return;
        }

        int drawn = 0;
        for (EggPlacement egg : unfound) {
            if (drawn >= current.maxPerPlayer()) {
                return;
            }
            if (drawParticle(player, world, egg)) {
                drawn++;
            }
        }
    }

    private boolean drawParticle(Player player, World world, EggPlacement egg) {
        Optional<EggType> type = types.find(egg.type());
        if (type.isEmpty()) {
            return false;
        }
        ParticleSpec spec = type.get().particle();
        if (!spec.isVisible()) {
            return false;
        }
        Location where = new Location(
                world,
                egg.position().centreX(),
                egg.position().centreY() + spec.height(),
                egg.position().centreZ());
        Optional<ParticleOptions> options = optionsFor(spec.particle(), where);
        if (options.isEmpty()) {
            return false;
        }

        Particles.spawn(
                player, where, options.get(), spec.count(), spec.spread(), spec.spread(), spec.spread(), spec.speed());
        return true;
    }

    private Optional<ParticleOptions> optionsFor(String name, Location where) {
        if (unreadable.contains(name)) {
            return Optional.empty();
        }
        Optional<ParticleOptions> read = ParticleOptions.parse(name, where);
        if (read.isEmpty()) {
            unreadable.add(name);
            report(name);
        }
        return read;
    }

    private void report(String name) {
        if (reported.add(name)) {
            logger.warn(
                    "The particle {} is not one the server knows, or its data cannot be read. That egg type shows"
                            + " none.",
                    name);
        }
    }
}
