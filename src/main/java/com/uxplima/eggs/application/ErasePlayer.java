package com.uxplima.eggs.application;

import java.util.Objects;
import java.util.Optional;

import com.uxplima.eggs.application.port.KnownPlayers;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.uxmlib.board.BoardStore;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.Standings;

public final class ErasePlayer {

    private final PlayerProgressStore progress;
    private final KnownPlayers names;
    private final BoardStore boards;
    private final Standings standings;
    private final Leaderboard leaderboard;

    public ErasePlayer(
            PlayerProgressStore progress,
            KnownPlayers names,
            BoardStore boards,
            Standings standings,
            Leaderboard leaderboard) {
        this.progress = Objects.requireNonNull(progress, "progress");
        this.names = Objects.requireNonNull(names, "names");
        this.boards = Objects.requireNonNull(boards, "boards");
        this.standings = Objects.requireNonNull(standings, "standings");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
    }

    public Optional<String> erase(String name) {
        Objects.requireNonNull(name, "name");
        Optional<KnownPlayers.Known> found = names.named(name);
        found.ifPresent(known -> {
            progress.erase(known.player());
            boards.erase(known.player());
            if (standings.loaded(known.player())) {
                standings.load(known.player());
            }
            leaderboard.refresh();
        });
        return found.map(KnownPlayers.Known::name);
    }
}
