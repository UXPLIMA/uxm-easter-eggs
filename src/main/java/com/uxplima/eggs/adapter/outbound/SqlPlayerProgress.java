package com.uxplima.eggs.adapter.outbound;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.PlayerProgress;
import com.uxplima.eggs.domain.Standing;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.Sql;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlPlayerProgress implements PlayerProgressStore, Listener {

    private final String selectSql;
    private final String deleteOneSql;
    private final String deleteEggSql;
    private final String deletePlayerSql;
    private final String insertSql;
    private final String topSql;

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final Map<UUID, Map<EggId, Instant>> online = new ConcurrentHashMap<>();
    private final DataSynchronizer sync;

    static final String CHANNEL = "uxmeastereggs:found";

    public SqlPlayerProgress(
            Database database, String table, Scheduler scheduler, Logger logger, DataSynchronizer sync) {
        Objects.requireNonNull(table, "table");
        this.selectSql = "SELECT egg_id, found_at_ms FROM " + table + " WHERE player_id = ?";
        this.deleteOneSql = "DELETE FROM " + table + " WHERE player_id = ? AND egg_id = ?";
        this.deleteEggSql = "DELETE FROM " + table + " WHERE egg_id = ?";
        this.deletePlayerSql = "DELETE FROM " + table + " WHERE player_id = ?";
        this.insertSql = "INSERT INTO " + table + " (player_id, egg_id, found_at_ms) VALUES (?, ?, ?)";
        this.topSql = "SELECT player_id, COUNT(*) AS found FROM " + table
                + " GROUP BY player_id ORDER BY found DESC, player_id ASC LIMIT ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.sync = Objects.requireNonNull(sync, "sync");
        sync.subscribe(CHANNEL, this::heard);
    }

    @Override
    public PlayerProgress of(UUID player) {
        Objects.requireNonNull(player, "player");
        Map<EggId, Instant> found = online.get(player);
        return found == null ? PlayerProgress.empty(player) : new PlayerProgress(player, found);
    }

    @Override
    public void record(UUID player, EggId egg, Instant when) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(egg, "egg");
        Objects.requireNonNull(when, "when");

        online.computeIfAbsent(player, id -> new ConcurrentHashMap<>()).put(egg, when);
        scheduler.async(() -> write(player, egg, when));
    }

    @Override
    public void forget(EggId egg) {
        Objects.requireNonNull(egg, "egg");
        online.values().forEach(found -> found.remove(egg));
        scheduler.async(() -> {
            try {
                database.inTransaction(
                        sql -> sql.update(deleteEggSql, statement -> statement.setString(1, egg.toString())));
            } catch (RuntimeException writeFailed) {
                logger.warn("Cannot delete the discoveries of the egg {}", egg, writeFailed);
            }
        });
    }

    @Override
    public void erase(UUID player) {
        Objects.requireNonNull(player, "player");
        database.inTransaction(
                sql -> sql.update(deletePlayerSql, statement -> statement.setString(1, player.toString())));
        online.computeIfPresent(player, (id, found) -> new ConcurrentHashMap<>());
        tell(player);
    }

    @Override
    public List<Standing> top(int limit) {
        if (limit < 1) {
            return List.of();
        }
        try {
            List<Standing> rows = new Sql(database)
                    .query(
                            topSql,
                            statement -> statement.setInt(1, limit),
                            row -> new Standing(UUID.fromString(row.getString("player_id")), row.getInt("found")));
            return List.copyOf(rows);
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the leaderboard", readFailed);
            return List.of();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        try {
            online.put(player, read(player));
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the found eggs of {}; they start with none", player, readFailed);
            online.put(player, new ConcurrentHashMap<>());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        online.remove(event.getPlayer().getUniqueId());
    }

    private Map<EggId, Instant> read(UUID player) {
        Map<EggId, Instant> found = new HashMap<>();
        List<Map.Entry<EggId, Instant>> rows = new Sql(database)
                .query(
                        selectSql,
                        statement -> statement.setString(1, player.toString()),
                        row -> Map.entry(
                                new EggId(UUID.fromString(row.getString("egg_id"))),
                                Instant.ofEpochMilli(row.getLong("found_at_ms"))));
        for (Map.Entry<EggId, Instant> row : new ArrayList<>(rows)) {
            found.put(row.getKey(), row.getValue());
        }
        return new ConcurrentHashMap<>(found);
    }

    private void write(UUID player, EggId egg, Instant when) {
        try {
            database.inTransaction(sql -> {
                sql.update(deleteOneSql, statement -> {
                    statement.setString(1, player.toString());
                    statement.setString(2, egg.toString());
                });
                sql.update(insertSql, statement -> {
                    statement.setString(1, player.toString());
                    statement.setString(2, egg.toString());
                    statement.setLong(3, when.toEpochMilli());
                });
            });
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot store the find of {} on the egg {}", player, egg, writeFailed);
            return;
        }
        tell(player);
    }

    private void tell(UUID player) {
        try {
            sync.publish(CHANNEL, player.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that {} found an egg", player, notTold);
        }
    }

    private void heard(String message) {
        UUID player = UUID.fromString(message);
        if (!online.containsKey(player)) {
            return;
        }
        Map<EggId, Instant> fresh = read(player);
        online.computeIfPresent(player, (id, held) -> fresh);
    }
}
