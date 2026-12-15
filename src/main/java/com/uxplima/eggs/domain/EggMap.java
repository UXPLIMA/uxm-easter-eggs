package com.uxplima.eggs.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EggMap {

    private static final int CHUNK_SIZE = 16;

    private final Map<EggId, EggPlacement> byId = new ConcurrentHashMap<>();
    private final Map<EggPosition, EggPlacement> byPosition = new ConcurrentHashMap<>();
    private final Map<String, Map<Long, List<EggPlacement>>> byChunk = new ConcurrentHashMap<>();

    public EggMap() {}

    public static EggMap of(Collection<EggPlacement> placements) {
        Objects.requireNonNull(placements, "placements");
        EggMap map = new EggMap();
        placements.forEach(map::add);
        return map;
    }

    public boolean add(EggPlacement placement) {
        Objects.requireNonNull(placement, "placement");
        if (byPosition.putIfAbsent(placement.position(), placement) != null) {
            return false;
        }
        byId.put(placement.id(), placement);
        bucket(placement.position()).add(placement);
        return true;
    }

    public boolean replace(EggPlacement placement) {
        Objects.requireNonNull(placement, "placement");
        EggPlacement current = byId.get(placement.id());
        if (current == null) {
            return false;
        }
        if (current.position().equals(placement.position())) {
            byPosition.put(placement.position(), placement);
            List<EggPlacement> column = bucket(placement.position());
            column.remove(current);
            column.add(placement);
        } else {
            if (byPosition.putIfAbsent(placement.position(), placement) != null) {
                return false;
            }
            byPosition.remove(current.position(), current);
            bucket(current.position()).remove(current);
            bucket(placement.position()).add(placement);
        }
        byId.put(placement.id(), placement);
        return true;
    }

    public Optional<EggPlacement> remove(EggId id) {
        Objects.requireNonNull(id, "id");
        EggPlacement removed = byId.remove(id);
        if (removed == null) {
            return Optional.empty();
        }
        byPosition.remove(removed.position(), removed);
        bucket(removed.position()).remove(removed);
        return Optional.of(removed);
    }

    public Optional<EggPlacement> byId(EggId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(byId.get(id));
    }

    public Optional<EggPlacement> at(EggPosition position) {
        Objects.requireNonNull(position, "position");
        return Optional.ofNullable(byPosition.get(position));
    }

    public List<EggPlacement> all() {
        return List.copyOf(byId.values());
    }

    public int size() {
        return byId.size();
    }

    public List<EggPlacement> ofType(EggTypeId type) {
        Objects.requireNonNull(type, "type");
        return byId.values().stream().filter(egg -> egg.type().equals(type)).toList();
    }

    public List<EggPlacement> near(String world, double x, double y, double z, double radius) {
        Objects.requireNonNull(world, "world");
        if (radius <= 0.0d) {
            return List.of();
        }
        Map<Long, List<EggPlacement>> columns = byChunk.get(world);
        if (columns == null || columns.isEmpty()) {
            return List.of();
        }

        int centreChunkX = Math.floorDiv((int) Math.floor(x), CHUNK_SIZE);
        int centreChunkZ = Math.floorDiv((int) Math.floor(z), CHUNK_SIZE);
        int span = (int) Math.ceil(radius / CHUNK_SIZE);
        double radiusSquared = radius * radius;

        List<EggPlacement> found = new ArrayList<>();
        for (int chunkX = centreChunkX - span; chunkX <= centreChunkX + span; chunkX++) {
            for (int chunkZ = centreChunkZ - span; chunkZ <= centreChunkZ + span; chunkZ++) {
                List<EggPlacement> column = columns.get(EggPosition.chunkKey(chunkX, chunkZ));
                if (column == null) {
                    continue;
                }
                for (EggPlacement egg : column) {
                    if (egg.position().distanceSquaredTo(x, y, z) <= radiusSquared) {
                        found.add(egg);
                    }
                }
            }
        }
        return List.copyOf(found);
    }

    private List<EggPlacement> bucket(EggPosition position) {
        return byChunk.computeIfAbsent(position.world(), world -> new ConcurrentHashMap<>())
                .computeIfAbsent(position.chunkKey(), key -> new CopyOnWriteArrayList<>());
    }
}
