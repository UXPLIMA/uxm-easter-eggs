package com.uxplima.eggs.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.eggs.adapter.outbound.PluginSettings;
import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.Standing;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class LeaderboardMenu {

    public static final String MENU = "leaderboard";

    public static final int ROWS = 3;

    private final Server server;
    private final Scheduler scheduler;
    private final Windows windows;
    private final PluginSettings settings;
    private final PlayerProgressStore store;
    private final EggPlacements placements;

    public LeaderboardMenu(
            MenuBindings bindings,
            Server server,
            Scheduler scheduler,
            Windows windows,
            PluginSettings settings,
            PlayerProgressStore store,
            EggPlacements placements) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.windows = Objects.requireNonNull(windows, "windows");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.store = Objects.requireNonNull(store, "store");
        this.placements = Objects.requireNonNull(placements, "placements");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("eggs:standings", LeaderboardMenu::rows);
        bindings.condition("eggs:nobody", LeaderboardMenu::nobody);
        registerStandingValues(bindings);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        int depth = settings.current().menus().leaderboardSize();
        scheduler.async(() -> {
            int total = placements.total();
            List<Rows.StandingRow> board = number(store.top(depth), total);
            scheduler.entity(player, () -> {
                if (player.isOnline()) {
                    windows.open(player, MENU, new Rows.Board(board));
                }
            });
        });
    }

    private List<Rows.StandingRow> number(List<Standing> board, int total) {
        List<Rows.StandingRow> rows = new ArrayList<>();
        for (Standing standing : board) {
            @Nullable String name = server.getOfflinePlayer(standing.player()).getName();
            rows.add(new Rows.StandingRow(
                    rows.size(), standing, name == null ? standing.player().toString() : name, total));
        }
        return List.copyOf(rows);
    }

    private static List<Rows.StandingRow> rows(MenuContext context) {
        return context.subject(Rows.Board.class).rows();
    }

    private static boolean nobody(MenuContext context, Map<String, String> arguments) {
        return rows(context).isEmpty();
    }

    private void registerStandingValues(MenuBindings bindings) {
        bindings.placeholder("player", context -> ofRow(context, Rows.StandingRow::name));
        bindings.placeholder(
                "player_id",
                context -> ofRow(context, row -> row.standing().player().toString()));
        bindings.placeholder("rank", context -> ofRow(context, row -> text(row.rank())));
        bindings.placeholder("board_position", context -> ofRow(context, row -> text(row.index())));
        bindings.placeholder(
                "board_found",
                context -> ofRow(context, row -> text(row.standing().found())));
        bindings.placeholder("board_total", context -> ofRow(context, row -> text(row.total())));
    }

    private static String ofRow(MenuContext context, Function<Rows.StandingRow, String> of) {
        return Rows.standingRowOf(context).map(of).orElse("");
    }

    private static String text(int number) {
        return String.valueOf(number);
    }
}
