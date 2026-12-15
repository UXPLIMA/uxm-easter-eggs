package com.uxplima.eggs.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.eggs.adapter.ValueNames;
import com.uxplima.eggs.adapter.inbound.EggMoments;
import com.uxplima.eggs.adapter.inbound.EggPresenter;
import com.uxplima.eggs.adapter.inbound.command.AdminCommand;
import com.uxplima.eggs.adapter.inbound.command.BoardSuggestions;
import com.uxplima.eggs.adapter.inbound.command.EggArguments;
import com.uxplima.eggs.adapter.inbound.command.EggIdSuggestions;
import com.uxplima.eggs.adapter.inbound.command.EggPieceSuggestions;
import com.uxplima.eggs.adapter.inbound.command.EggTypeSuggestions;
import com.uxplima.eggs.adapter.inbound.command.EggsCommand;
import com.uxplima.eggs.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.eggs.adapter.inbound.gui.AdminEggMenu;
import com.uxplima.eggs.adapter.inbound.gui.CollectionMenu;
import com.uxplima.eggs.adapter.inbound.gui.LeaderboardMenu;
import com.uxplima.eggs.adapter.inbound.gui.MenuWords;
import com.uxplima.eggs.adapter.inbound.gui.TypePickerMenu;
import com.uxplima.eggs.adapter.inbound.gui.Windows;
import com.uxplima.eggs.adapter.inbound.listener.EggClickListener;
import com.uxplima.eggs.adapter.inbound.listener.EggProtectionListener;
import com.uxplima.eggs.adapter.inbound.listener.LanguageListener;
import com.uxplima.eggs.adapter.inbound.listener.SessionListener;
import com.uxplima.eggs.adapter.outbound.EggPlaceholders;
import com.uxplima.eggs.adapter.outbound.EggsBoardText;
import com.uxplima.eggs.adapter.outbound.FileEggTypes;
import com.uxplima.eggs.adapter.outbound.IdleParticleTask;
import com.uxplima.eggs.adapter.outbound.PluginHealth;
import com.uxplima.eggs.adapter.outbound.PluginSettings;
import com.uxplima.eggs.adapter.outbound.RadarTask;
import com.uxplima.eggs.adapter.outbound.ServerRewards;
import com.uxplima.eggs.adapter.outbound.SqlEggPlacements;
import com.uxplima.eggs.adapter.outbound.SqlKnownPlayers;
import com.uxplima.eggs.adapter.outbound.SqlPlayerProgress;
import com.uxplima.eggs.adapter.outbound.economy.EggsWallet;
import com.uxplima.eggs.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.eggs.application.EditEgg;
import com.uxplima.eggs.application.EggBoards;
import com.uxplima.eggs.application.ErasePlayer;
import com.uxplima.eggs.application.FindEgg;
import com.uxplima.eggs.application.FindNearbyEggs;
import com.uxplima.eggs.application.PlaceEgg;
import com.uxplima.eggs.application.RadarSwitch;
import com.uxplima.eggs.application.RemoveEgg;
import com.uxplima.eggs.application.ViewProgress;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.domain.BoardKind;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.Milestone;
import com.uxplima.eggs.domain.MoneyGrant;
import com.uxplima.eggs.domain.Reward;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.BoardPresence;
import com.uxplima.uxmlib.board.BoardRecorder;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.SqlBoardStore;
import com.uxplima.uxmlib.board.Standings;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MESSAGES = "messages";

    private static final String[] SHIPPED_TYPES = {"common", "golden"};
    private static final String MIGRATIONS = "db/migration";
    private static final String TYPES_FOLDER = "types";

    private static final String MENUS = "menus";

    private record Window(String id, int rows) {}

    private static final List<Window> WINDOWS = List.of(
            new Window(CollectionMenu.MENU, CollectionMenu.ROWS),
            new Window(LeaderboardMenu.MENU, LeaderboardMenu.ROWS),
            new Window(AdminEggMenu.MENU, AdminEggMenu.ROWS),
            new Window(TypePickerMenu.MENU, TypePickerMenu.ROWS));

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle boardTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private @Nullable IdleParticleTask particles;
    private @Nullable RadarTask radarTask;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);

        Database opened = openDatabase();
        this.database = opened;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                opened,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;

        FileEggTypes types = new FileEggTypes(
                dataFolder.resolve(TYPES_FOLDER),
                text -> styler().apply(text, settings.current().language().defaultLocale()),
                plugin.getSLF4JLogger());
        SqlEggPlacements placements = new SqlEggPlacements(
                opened, settings.current().storage().table("placement"), scheduler, plugin.getSLF4JLogger());
        SqlPlayerProgress progress = new SqlPlayerProgress(
                opened, settings.current().storage().table("discovery"), scheduler, plugin.getSLF4JLogger(), sync);
        Clock boardClock = Clock.systemUTC();
        SqlBoardStore boardRepository = new SqlBoardStore(
                opened,
                settings.current().storage().table("board"),
                settings.current().storage().table("name"),
                plugin.getLogger());
        Leaderboard board = new Leaderboard(
                boardRepository,
                java.util.Arrays.stream(BoardKind.values())
                        .map(BoardKind::board)
                        .toList(),
                this::nameOf,
                () -> settings.current().leaderboard(),
                boardClock);
        Standings standings = new Standings(boardRepository, board);
        BoardRecorder recorder = new BoardRecorder(boardRepository, board, standings, scheduler::async, boardClock);
        BoardPresence presence = new BoardPresence(standings, boardRepository);
        plugin.getServer().getPluginManager().registerEvents(presence, plugin);
        presence.loadOnline(plugin.getServer().getOnlinePlayers(), scheduler::async);

        EggsWallet wallet = buildWallet(settings.current());
        ServerRewards rewards = new ServerRewards(plugin.getServer(), scheduler, wallet, plugin.getSLF4JLogger());
        reportUnpayableRewards(wallet, settings.current(), types);

        FindEgg findEgg = new FindEgg(
                types,
                placements,
                progress,
                rewards,
                new EggBoards(recorder::add),
                () -> settings.current().rules());
        PlaceEgg placeEgg = new PlaceEgg(types, placements);
        EditEgg editEgg = new EditEgg(types, placements);
        RemoveEgg removeEgg = new RemoveEgg(placements, progress);
        ViewProgress viewProgress = new ViewProgress(placements, progress, types);
        FindNearbyEggs nearby = new FindNearbyEggs(placements, progress);
        RadarSwitch radar = new RadarSwitch(settings.current().radar().defaultOn());

        MenuBindings bindings = buildEngine(scheduler, messages);
        Windows menus = Objects.requireNonNull(windows);
        CollectionMenu collection = new CollectionMenu(bindings, menus, settings, messages, viewProgress);
        LeaderboardMenu leaderboard =
                new LeaderboardMenu(bindings, plugin.getServer(), scheduler, menus, settings, progress, placements);
        AdminEggMenu editor =
                new AdminEggMenu(bindings, plugin.getServer(), menus, messages, placements, types, removeEgg);
        TypePickerMenu picker = new TypePickerMenu(bindings, menus, types, placeEgg, messages);
        readWindows();
        for (String unanswered : bindings.validate(menus.specs())) {
            plugin.getSLF4JLogger().warn("A window of this plugin names '{}', and nothing answers it.", unanswered);
        }

        EggMoments moments = new EggMoments(plugin.getServer(), scheduler, messages, wallet, styler());
        EggPresenter presenter = new EggPresenter(messages, settings, moments);

        IdleParticleTask particleTask = new IdleParticleTask(
                plugin.getServer(),
                scheduler,
                nearby,
                types,
                () -> settings.current().particles(),
                plugin.getSLF4JLogger());
        this.particles = particleTask;
        RadarTask radarLoop = new RadarTask(
                plugin.getServer(),
                scheduler,
                nearby,
                radar,
                messages,
                () -> settings.current().radar());
        this.radarTask = radarLoop;

        registerListeners(progress, findEgg, placements, presenter, radar);
        registerCommands(
                dataFolder,
                scheduler,
                messages,
                types,
                placements,
                placeEgg,
                editEgg,
                removeEgg,
                collection,
                leaderboard,
                board,
                editor,
                picker,
                radar,
                moments,
                () -> reloadAll(types, particleTask, radarLoop, wallet),
                languageChoices,
                new ErasePlayer(
                        progress,
                        new SqlKnownPlayers(opened, settings.current().storage().table("name")),
                        boardRepository,
                        standings,
                        board));
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        this.boardTask = scheduler.asyncTimer(
                java.time.Duration.ZERO, settings.current().leaderboard().refresh(), handle -> board.refresh());
        registerPlaceholders(
                viewProgress,
                new BoardAnswers(
                        board,
                        standings,
                        new EggsBoardText((key, reader, values) -> wordFor(
                                messages,
                                key,
                                reader == null ? null : plugin.getServer().getOfflinePlayer(reader),
                                values)),
                        () -> settings.current().leaderboard().emptyHead()));
    }

    private MenuBindings buildEngine(Scheduler scheduler, Messages messages) {
        MenuBindings bindings = new MenuBindings();
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(new MenuWords(messages, styler()), () -> styler().theme(), bindings.placeholders()),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        MenuBasics.register(bindings, engine);
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;
        this.windows = new Windows(engine, messages, plugin.getDataFolder().toPath(), Log.of(plugin.getLogger()));
        return bindings;
    }

    private void readWindows() {
        Windows opened = windows;
        if (opened == null) {
            return;
        }
        for (Window window : WINDOWS) {
            opened.read(window.id(), window.rows());
        }
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (boardTask != null) {
            boardTask.cancel();
            boardTask = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
        }
        if (particles != null) {
            particles.close();
        }
        if (radarTask != null) {
            radarTask.close();
        }
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private EggsWallet buildWallet(PluginSettings.Snapshot current) {
        return new EggsWallet(ServerCurrencies.of(
                plugin.getName(), current.economy().treasuryWait(), System.getLogger(plugin.getName())));
    }

    private void reportUnpayableRewards(EggsWallet wallet, PluginSettings.Snapshot current, FileEggTypes types) {
        Map<String, Reward> rewards = new LinkedHashMap<>();
        for (EggType type : types.all()) {
            rewards.put("The egg type " + type.id().value(), type.reward());
        }
        for (Milestone milestone : current.rules().milestones().milestones()) {
            rewards.put("The milestone at " + milestone.at(), milestone.reward());
        }
        rewards.put("The completion reward", current.rules().completion().reward());
        for (Map.Entry<String, Reward> named : rewards.entrySet()) {
            for (MoneyGrant grant : named.getValue().money()) {
                wallet.problemWith(grant.backend())
                        .ifPresent(problem -> plugin.getSLF4JLogger().warn("{} {}", named.getKey(), problem));
            }
        }
    }

    private void registerListeners(
            SqlPlayerProgress progress,
            FindEgg findEgg,
            SqlEggPlacements placements,
            EggPresenter presenter,
            RadarSwitch radar) {

        var manager = plugin.getServer().getPluginManager();
        manager.registerEvents(progress, plugin);
        manager.registerEvents(new EggClickListener(placements, findEgg, presenter), plugin);
        manager.registerEvents(new EggProtectionListener(placements), plugin);
        manager.registerEvents(new SessionListener(radar), plugin);
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            Messages messages,
            FileEggTypes types,
            SqlEggPlacements placements,
            PlaceEgg placeEgg,
            EditEgg editEgg,
            RemoveEgg removeEgg,
            CollectionMenu collection,
            LeaderboardMenu leaderboard,
            Leaderboard board,
            AdminEggMenu editor,
            TypePickerMenu picker,
            RadarSwitch radar,
            EggMoments moments,
            Runnable reload,
            LanguageChoices languageChoices,
            ErasePlayer erase) {

        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(EggTypeSuggestions.KEY, new EggTypeSuggestions(types))
                .suggestions(EggIdSuggestions.KEY, new EggIdSuggestions(placements))
                .suggestions(EggPieceSuggestions.KEY, new EggPieceSuggestions())
                .suggestions(
                        BoardSuggestions.BOARD,
                        new BoardSuggestions(() -> java.util.Arrays.stream(BoardKind.values())
                                .map(BoardKind::word)
                                .toList()))
                .suggestions(
                        BoardSuggestions.PERIOD,
                        new BoardSuggestions(() -> settings.current().leaderboard().periods().stream()
                                .sorted()
                                .map(BoardPeriod::word)
                                .toList()));

        if (commands.isEnabled(EggsCommand.KEY, "eggs")) {
            AnnotatedCommands.register(
                    plugin,
                    new EggsCommand(
                            collection,
                            leaderboard,
                            board,
                            radar,
                            messages,
                            settings,
                            moments,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmeastereggs")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            placeEgg,
                            editEgg,
                            removeEgg,
                            placements,
                            new EggArguments(placements),
                            editor,
                            picker,
                            messages,
                            reload,
                            plugin.getPluginMeta().getVersion(),
                            scheduler,
                            this::healthChecks,
                            erase),
                    resolvers,
                    scheduler);
        }
    }

    private void registerPlaceholders(ViewProgress progress, BoardAnswers boards) {
        this.unpublish = PlaceholderExpansions.registered(
                        EggPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry().fallback(new EggPlaceholders(progress, boards)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private String nameOf(UUID player) {
        String name = plugin.getServer().getOfflinePlayer(player).getName();
        return name == null ? player.toString() : name;
    }

    private static String wordFor(
            Messages messages, Keys key, @Nullable OfflinePlayer viewer, Map<String, String> values) {
        Player online = viewer == null ? null : viewer.getPlayer();
        Audience reader = online == null ? Audience.empty() : online;
        TagResolver[] filled = values.entrySet().stream()
                .map(entry -> Text.placeholder(entry.getKey(), entry.getValue()))
                .toArray(TagResolver[]::new);
        return PlainTextComponentSerializer.plainText().serialize(messages.render(reader, key, filled));
    }

    private void reloadAll(FileEggTypes types, IdleParticleTask particleTask, RadarTask radarLoop, EggsWallet wallet) {
        settings.reload();
        types.reload();
        wallet.use(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
        reportUnpayableRewards(wallet, settings.current(), types);
        particleTask.reload();
        radarLoop.reload();
        readWindows();
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), "placement");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale(), ValueNames::supplied);
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
        for (String type : SHIPPED_TYPES) {
            saveIfAbsent(dataFolder, TYPES_FOLDER + "/" + type + ".conf");
        }
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
