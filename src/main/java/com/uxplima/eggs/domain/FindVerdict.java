package com.uxplima.eggs.domain;

import java.time.Duration;
import java.util.Objects;

public sealed interface FindVerdict {

    record FirstFind() implements FindVerdict {
        public static final FirstFind INSTANCE = new FirstFind();
    }

    record RepeatFind() implements FindVerdict {
        public static final RepeatFind INSTANCE = new RepeatFind();
    }

    record AlreadyFound() implements FindVerdict {
        public static final AlreadyFound INSTANCE = new AlreadyFound();
    }

    record Cooling(Duration remaining) implements FindVerdict {

        public Cooling {
            Objects.requireNonNull(remaining, "remaining");
            if (remaining.isNegative()) {
                throw new IllegalArgumentException("a remaining wait must not be negative, got: " + remaining);
            }
        }
    }

    default boolean pays() {
        return this instanceof FirstFind || this instanceof RepeatFind;
    }
}
