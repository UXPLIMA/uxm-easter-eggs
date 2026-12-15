package com.uxplima.eggs.adapter.outbound;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggMap;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggTypeId;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.Sql;
import com.uxplima.uxmlib.storage.sql.StatementBinder;
import org.slf4j.Logger;

public final class SqlEggPlacements implements EggPlacements {

    private final String selectAllSql;
    private final String insertSql;
    private final String deleteSql;
    private final String updateSql;

    private final Database database;
    private final Scheduler scheduler;
    private final Logger logger;
    private final EggMap map;

    public SqlEggPlacements(Database database, String table, Scheduler scheduler, Logger logger) {
        Objects.requireNonNull(table, "table");
        this.selectAllSql = "SELECT egg_id, egg_type, world, x, y, z FROM " + table;
        this.insertSql = "INSERT INTO " + table + " (egg_id, egg_type, world, x, y, z) VALUES (?, ?, ?, ?, ?, ?)";
        this.deleteSql = "DELETE FROM " + table + " WHERE egg_id = ?";
        this.updateSql = "UPDATE " + table + " SET egg_type = ?, world = ?, x = ?, y = ?, z = ? WHERE egg_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.map = EggMap.of(readAll());
    }

    @Override
    public List<EggPlacement> all() {
        return map.all();
    }

    @Override
    public List<EggPlacement> ofType(EggTypeId type) {
        return map.ofType(type);
    }

    @Override
    public int total() {
        return map.size();
    }

    @Override
    public Optional<EggPlacement> byId(EggId id) {
        return map.byId(id);
    }

    @Override
    public Optional<EggPlacement> at(EggPosition position) {
        return map.at(position);
    }

    @Override
    public List<EggPlacement> near(String world, double x, double y, double z, double radius) {
        return map.near(world, x, y, z, radius);
    }

    @Override
    public boolean add(EggPlacement placement) {
        Objects.requireNonNull(placement, "placement");
        if (!map.add(placement)) {
            return false;
        }
        scheduler.async(() -> write(placement));
        return true;
    }

    @Override
    public boolean replace(EggPlacement placement) {
        Objects.requireNonNull(placement, "placement");
        if (!map.replace(placement)) {
            return false;
        }
        scheduler.async(() -> amend(placement));
        return true;
    }

    @Override
    public Optional<EggPlacement> remove(EggId id) {
        Objects.requireNonNull(id, "id");
        Optional<EggPlacement> removed = map.remove(id);
        removed.ifPresent(placement -> scheduler.async(() -> erase(placement)));
        return removed;
    }

    private List<EggPlacement> readAll() {
        try {
            return new Sql(database)
                    .query(
                            selectAllSql,
                            StatementBinder.NONE,
                            row -> new EggPlacement(
                                    new EggId(UUID.fromString(row.getString("egg_id"))),
                                    EggTypeId.of(row.getString("egg_type")),
                                    new EggPosition(
                                            row.getString("world"),
                                            row.getInt("x"),
                                            row.getInt("y"),
                                            row.getInt("z"))));
        } catch (RuntimeException readFailed) {
            logger.error("Cannot read the placed eggs. The map starts empty.", readFailed);
            return List.of();
        }
    }

    private void write(EggPlacement placement) {
        try {
            database.inTransaction(sql -> sql.update(insertSql, statement -> {
                statement.setString(1, placement.id().toString());
                statement.setString(2, placement.type().value());
                statement.setString(3, placement.position().world());
                statement.setInt(4, placement.position().x());
                statement.setInt(5, placement.position().y());
                statement.setInt(6, placement.position().z());
            }));
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot store the egg {}", placement.id(), writeFailed);
        }
    }

    private void amend(EggPlacement placement) {
        try {
            database.inTransaction(sql -> sql.update(updateSql, statement -> {
                statement.setString(1, placement.type().value());
                statement.setString(2, placement.position().world());
                statement.setInt(3, placement.position().x());
                statement.setInt(4, placement.position().y());
                statement.setInt(5, placement.position().z());
                statement.setString(6, placement.id().toString());
            }));
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot change the egg {}", placement.id(), writeFailed);
        }
    }

    private void erase(EggPlacement placement) {
        try {
            database.inTransaction(sql -> sql.update(
                    deleteSql,
                    statement -> statement.setString(1, placement.id().toString())));
        } catch (RuntimeException writeFailed) {
            logger.warn("Cannot delete the egg {}", placement.id(), writeFailed);
        }
    }
}
