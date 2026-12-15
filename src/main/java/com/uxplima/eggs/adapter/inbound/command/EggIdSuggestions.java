package com.uxplima.eggs.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class EggIdSuggestions implements SuggestionSource {

    public static final String KEY = "egg-ids";

    private static final int LIMIT = 50;

    private final EggPlacements placements;

    public EggIdSuggestions(EggPlacements placements) {
        this.placements = Objects.requireNonNull(placements, "placements");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        int offered = 0;
        for (EggPlacement placement : placements.all()) {
            if (offered >= LIMIT) {
                break;
            }
            String shortForm = placement.id().shortForm();
            if (shortForm.startsWith(typed)) {
                builder.suggest(shortForm);
                offered++;
            }
        }
        return builder.buildFuture();
    }
}
