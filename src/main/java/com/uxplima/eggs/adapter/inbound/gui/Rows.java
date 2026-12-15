package com.uxplima.eggs.adapter.inbound.gui;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import com.uxplima.eggs.application.ViewProgress;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.Standing;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class Rows {

    private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/=]{60,}");

    private static final String HEAD = "head:";

    private Rows() {}

    public record TypeRow(int index, ViewProgress.ByType progress, boolean hidden) {

        public TypeRow {
            Objects.requireNonNull(progress, "progress");
            if (index < 0) {
                throw new IllegalArgumentException("a row index starts at zero, got: " + index);
            }
        }

        public EggType type() {
            return progress.type();
        }
    }

    public record PickRow(int index, EggType type) {

        public PickRow {
            Objects.requireNonNull(type, "type");
            if (index < 0) {
                throw new IllegalArgumentException("a row index starts at zero, got: " + index);
            }
        }
    }

    public record PlacementRow(int index, EggPlacement placement, String texture, String icon) {

        public PlacementRow {
            Objects.requireNonNull(placement, "placement");
            Objects.requireNonNull(texture, "texture");
            Objects.requireNonNull(icon, "icon");
            if (index < 0) {
                throw new IllegalArgumentException("a row index starts at zero, got: " + index);
            }
        }
    }

    public record StandingRow(int index, Standing standing, String name, int total) {

        public StandingRow {
            Objects.requireNonNull(standing, "standing");
            Objects.requireNonNull(name, "name");
            if (index < 0) {
                throw new IllegalArgumentException("a row index starts at zero, got: " + index);
            }
        }

        public int rank() {
            return index + 1;
        }
    }

    public record Board(List<StandingRow> rows) {

        public Board {
            rows = List.copyOf(Objects.requireNonNull(rows, "rows"));
        }
    }

    public record Target(EggPosition position) {

        public Target {
            Objects.requireNonNull(position, "position");
        }
    }

    public static Optional<TypeRow> typeRowOf(MenuContext context) {
        Objects.requireNonNull(context, "context");
        return context.entry().filter(TypeRow.class::isInstance).map(TypeRow.class::cast);
    }

    public static Optional<PickRow> pickRowOf(MenuContext context) {
        Objects.requireNonNull(context, "context");
        return context.entry().filter(PickRow.class::isInstance).map(PickRow.class::cast);
    }

    public static Optional<PlacementRow> placementRowOf(MenuContext context) {
        Objects.requireNonNull(context, "context");
        return context.entry().filter(PlacementRow.class::isInstance).map(PlacementRow.class::cast);
    }

    public static Optional<StandingRow> standingRowOf(MenuContext context) {
        Objects.requireNonNull(context, "context");
        return context.entry().filter(StandingRow.class::isInstance).map(StandingRow.class::cast);
    }

    public static String head(MenuContext context, String texture, String fallback) {
        return head(context, texture, "", fallback);
    }

    public static String head(MenuContext context, String texture, String icon, String fallback) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(texture, "texture");
        Objects.requireNonNull(icon, "icon");
        String value = texture.trim();
        boolean usable = value.startsWith("http://")
                || value.startsWith("https://")
                || BASE64.matcher(value).matches();
        if (usable) {
            return HEAD + value;
        }
        return icon.isBlank() ? local(context, fallback) : icon.trim();
    }

    public static String local(MenuContext context, String name) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(name, "name");
        return context.localPlaceholders().getOrDefault(name, "");
    }
}
