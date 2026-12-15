package com.uxplima.eggs.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.eggs.adapter.inbound.EggMoments;
import com.uxplima.eggs.adapter.inbound.Permissions;
import com.uxplima.eggs.adapter.inbound.gui.CollectionMenu;
import com.uxplima.eggs.adapter.inbound.gui.LeaderboardMenu;
import com.uxplima.eggs.adapter.outbound.PluginSettings;
import com.uxplima.eggs.application.RadarSwitch;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.domain.BoardKind;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = EggsCommand.KEY, fallbackName = "eggs", description = "See which eggs you have found")
@Permission(Permissions.USE)
public final class EggsCommand {

    public static final String KEY = "eggs";

    private final CollectionMenu collection;
    private final LeaderboardMenu leaderboardMenu;
    private final Leaderboard leaderboard;
    private final RadarSwitch radar;
    private final Messages messages;
    private final PluginSettings settings;
    private final EggMoments moments;
    private final LanguageChoices languageChoices;
    private final Supplier<LanguageSettings> languageSettings;

    public EggsCommand(
            CollectionMenu collection,
            LeaderboardMenu leaderboardMenu,
            Leaderboard leaderboard,
            RadarSwitch radar,
            Messages messages,
            PluginSettings settings,
            EggMoments moments,
            LanguageChoices languageChoices,
            Supplier<LanguageSettings> languageSettings) {
        this.collection = Objects.requireNonNull(collection, "collection");
        this.leaderboardMenu = Objects.requireNonNull(leaderboardMenu, "leaderboardMenu");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
        this.radar = Objects.requireNonNull(radar, "radar");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
        this.languageChoices = Objects.requireNonNull(languageChoices, "languageChoices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Subcommand("")
    @PlayerOnly
    public void open(Sender sender) {
        collection.open(player(sender));
    }

    @FromConfig(value = "radar", fallbackName = "radar", description = "Switch the radar on or off")
    @PlayerOnly
    public void radar(Sender sender) {
        Player player = player(sender);
        boolean on = radar.toggle(player.getUniqueId());
        moments.fire(
                player,
                on
                        ? settings.current().effects().radarOn()
                        : settings.current().effects().radarOff());
    }

    @FromConfig(value = "top", fallbackName = "top", description = "Open the leaderboard")
    public void top(
            Sender sender,
            @Arg(value = "board", optional = true, def = "") @SuggestUsing(BoardSuggestions.BOARD) String board,
            @Arg(value = "period", optional = true, def = "") @SuggestUsing(BoardSuggestions.PERIOD) String period) {
        if (board.isBlank() && sender.bukkit() instanceof Player player) {
            leaderboardMenu.open(player);
            return;
        }
        String boardWord = board.isBlank() ? BoardKind.FOUND.word() : board.toLowerCase(Locale.ROOT);
        String periodWord = period.isBlank() ? BoardPeriod.ALLTIME.word() : period.toLowerCase(Locale.ROOT);
        Optional<BoardKind> kind = BoardKind.byWord(boardWord);
        Optional<BoardPeriod> when = BoardPeriod.byWord(periodWord);
        if (kind.isEmpty() || when.isEmpty()) {
            messages.send(
                    sender.bukkit(),
                    Keys.TOP_UNKNOWN,
                    Text.placeholder("board", boardWord),
                    Text.placeholder("period", periodWord));
            return;
        }
        writeTop(sender.bukkit(), kind.get(), when.get());
    }

    private void writeTop(CommandSender sender, BoardKind board, BoardPeriod period) {
        List<Leaderboard.Row> rows = IntStream.rangeClosed(
                        1, settings.current().leaderboard().size())
                .mapToObj(place -> leaderboard.at(board.board(), period, place))
                .flatMap(Optional::stream)
                .toList();
        if (rows.isEmpty()) {
            messages.send(sender, Keys.TOP_EMPTY);
            return;
        }
        messages.send(
                sender,
                Keys.TOP_HEADER,
                Text.component("board", messages.render(sender, boardName(board))),
                Text.component("period", messages.render(sender, periodName(period))));
        for (int place = 0; place < rows.size(); place++) {
            Leaderboard.Row row = rows.get(place);
            messages.send(
                    sender,
                    Keys.TOP_LINE,
                    Text.placeholder("rank", String.valueOf(place + 1)),
                    Text.placeholder("player", row.name()),
                    Text.placeholder("score", String.valueOf(row.score())));
        }
    }

    private static Keys boardName(BoardKind board) {
        return switch (board) {
            case FOUND -> Keys.BOARD_FOUND;
        };
    }

    private static Keys periodName(BoardPeriod period) {
        return switch (period) {
            case ALLTIME -> Keys.PERIOD_ALLTIME;
            case MONTHLY -> Keys.PERIOD_MONTHLY;
            case WEEKLY -> Keys.PERIOD_WEEKLY;
            case DAILY -> Keys.PERIOD_DAILY;
        };
    }

    private static Player player(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmeastereggs.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmeastereggs.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = languageChoices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        languageChoices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmeastereggs.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        languageChoices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmeastereggs.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmeastereggs.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, languageChoices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                languageChoices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
