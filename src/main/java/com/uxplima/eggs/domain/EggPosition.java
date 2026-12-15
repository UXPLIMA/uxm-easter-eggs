package com.uxplima.eggs.domain;

import java.util.Objects;

public record EggPosition(String world, int x, int y, int z) {

    public EggPosition {
        Objects.requireNonNull(world, "world");
        if (world.isBlank()) {
            throw new IllegalArgumentException("a world name must not be blank");
        }
    }

    public double centreX() {
        return x + 0.5d;
    }

    public double centreY() {
        return y + 0.5d;
    }

    public double centreZ() {
        return z + 0.5d;
    }

    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = centreX() - px;
        double dy = centreY() - py;
        double dz = centreZ() - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    public long chunkKey() {
        return chunkKey(x >> 4, z >> 4);
    }

    public static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) ^ (chunkZ & 0xffffffffL);
    }
}
