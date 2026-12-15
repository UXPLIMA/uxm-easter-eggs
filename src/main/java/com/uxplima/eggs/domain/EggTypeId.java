package com.uxplima.eggs.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record EggTypeId(String value) implements Comparable<EggTypeId> {

    private static final Pattern ALLOWED = Pattern.compile("[a-z0-9_-]{1,32}");

    public EggTypeId {
        Objects.requireNonNull(value, "value");
        if (!ALLOWED.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "an egg type id holds 1 to 32 lower-case letters, digits, hyphens or underscores, got: " + value);
        }
    }

    public static EggTypeId of(String raw) {
        Objects.requireNonNull(raw, "raw");
        return new EggTypeId(raw.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isValid(String raw) {
        return raw != null
                && ALLOWED.matcher(raw.trim().toLowerCase(Locale.ROOT)).matches();
    }

    @Override
    public int compareTo(EggTypeId other) {
        return value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value;
    }
}
