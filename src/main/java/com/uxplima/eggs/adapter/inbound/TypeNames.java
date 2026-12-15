package com.uxplima.eggs.adapter.inbound;

import java.util.Objects;

import net.kyori.adventure.audience.Audience;

import com.uxplima.eggs.domain.EggType;
import com.uxplima.uxmlib.text.message.Messages;

public final class TypeNames {

    private TypeNames() {}

    public static String of(Messages messages, Audience viewer, EggType type) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(viewer, "viewer");
        Objects.requireNonNull(type, "type");
        return messages.expandLine(viewer, type.displayName());
    }
}
