package com.uxplima.eggs.adapter.outbound;

import java.util.Locale;
import java.util.Objects;

import org.bukkit.OfflinePlayer;

import com.uxplima.eggs.application.ViewProgress;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class EggPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmeastereggs";

    private final ViewProgress progress;
    private final BoardAnswers boards;

    public EggPlaceholders(ViewProgress progress, BoardAnswers boards) {
        this.progress = Objects.requireNonNull(progress, "progress");
        this.boards = Objects.requireNonNull(boards, "boards");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        String request = parameter.toLowerCase(Locale.ROOT);
        if (boards.handles(request)) {
            return player == null
                    ? boards.answer(null, null, request)
                    : boards.answer(player.getUniqueId(), player.getName(), request);
        }
        if (player == null) {
            return null;
        }
        ViewProgress.Snapshot snapshot = progress.of(player.getUniqueId());
        return switch (request) {
            case "found" -> String.valueOf(snapshot.found());
            case "total" -> String.valueOf(snapshot.total());
            case "percent" -> String.valueOf(snapshot.percent());
            case "complete" -> String.valueOf(snapshot.complete());
            default -> null;
        };
    }
}
