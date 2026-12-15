package com.uxplima.eggs.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class EggTypeSuggestions implements SuggestionSource {

    public static final String KEY = "egg-types";

    private final EggTypes types;

    public EggTypeSuggestions(EggTypes types) {
        this.types = Objects.requireNonNull(types, "types");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (EggType type : types.all()) {
            if (type.id().value().startsWith(typed)) {
                builder.suggest(type.id().value());
            }
        }
        return builder.buildFuture();
    }
}
