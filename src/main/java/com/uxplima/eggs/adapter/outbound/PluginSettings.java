package com.uxplima.eggs.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.uxplima.eggs.domain.Completion;
import com.uxplima.eggs.domain.EggRules;
import com.uxplima.eggs.domain.Milestone;
import com.uxplima.eggs.domain.MilestoneLadder;
import com.uxplima.eggs.domain.Reward;
import com.uxplima.uxmlib.board.BoardSettings;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings {

    private static final String[] OPERATOR_LISTS = {"milestones"};

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources, OPERATOR_LISTS);
    }

    public record Radar(boolean defaultOn, double radius, Duration interval, boolean actionBar) {

        public Radar {
            requirePositive("radar.radius", radius);
            requirePositive("radar.interval-ms", interval);
        }
    }

    public record Particles(Duration interval, double radius, int maxPerPlayer) {

        public Particles {
            requirePositive("particles.interval-ms", interval);
            requirePositive("particles.radius", radius);
            if (maxPerPlayer < 1) {
                throw new IllegalArgumentException(
                        "particles.max-eggs-per-player must be at least 1, got: " + maxPerPlayer);
            }
        }
    }

    public record Menus(int leaderboardSize, boolean hideMissing) {

        public Menus {
            if (leaderboardSize < 1) {
                throw new IllegalArgumentException("menu.leaderboard.size must be at least 1, got: " + leaderboardSize);
            }
        }
    }

    public record Economy(Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }
    }

    public record Effects(
            List<String> progress,
            List<String> milestone,
            List<String> milestoneBroadcast,
            List<String> completion,
            List<String> completionBroadcast,
            List<String> radarOn,
            List<String> radarOff) {

        public Effects {
            progress = List.copyOf(Objects.requireNonNull(progress, "progress"));
            milestone = List.copyOf(Objects.requireNonNull(milestone, "milestone"));
            milestoneBroadcast = List.copyOf(Objects.requireNonNull(milestoneBroadcast, "milestoneBroadcast"));
            completion = List.copyOf(Objects.requireNonNull(completion, "completion"));
            completionBroadcast = List.copyOf(Objects.requireNonNull(completionBroadcast, "completionBroadcast"));
            radarOn = List.copyOf(Objects.requireNonNull(radarOn, "radarOn"));
            radarOff = List.copyOf(Objects.requireNonNull(radarOff, "radarOff"));
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            Radar radar,
            Particles particles,
            Menus menus,
            Economy economy,
            EggRules rules,
            boolean announceProgress,
            Effects effects,
            BoardSettings leaderboard) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(radar, "radar");
            Objects.requireNonNull(particles, "particles");
            Objects.requireNonNull(menus, "menus");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(rules, "rules");
            Objects.requireNonNull(effects, "effects");
            Objects.requireNonNull(leaderboard, "leaderboard");
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                readRadar(config),
                readParticles(config),
                readMenus(config),
                readEconomy(config),
                readRules(config),
                config.getBoolean("find.announce-progress", true),
                readEffects(config),
                BoardSettings.read(config, "leaderboard"));
    }

    private static final String MILESTONE_SOUND = "[sound] entity.player.levelup 0.8 1.2";

    private static final String COMPLETION_SOUND = "[sound] ui.toast.challenge_complete 1.0 1.0";

    private static Effects readEffects(HoconConfig config) {
        return new Effects(
                readActions(config, "progress", List.of("[message] @egg.progress")),
                readActions(config, "milestone", List.of("[message] @milestone.reached", MILESTONE_SOUND)),
                readActions(config, "milestone-broadcast", List.of("[broadcast] @milestone.broadcast")),
                readActions(config, "completion", List.of("[message] @completion.reached", COMPLETION_SOUND)),
                readActions(config, "completion-broadcast", List.of("[broadcast] @completion.broadcast")),
                readActions(config, "radar-on", List.of("[message] @radar.on")),
                readActions(config, "radar-off", List.of("[message] @radar.off")));
    }

    private static List<String> readActions(HoconConfig config, String name, List<String> shipped) {
        if (config.nodeAt("effects", name).virtual()) {
            return shipped;
        }
        return List.copyOf(config.getList("effects." + name, String.class));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "eggs.db", "uxmeggs_");
    }

    private Radar readRadar(HoconConfig config) {
        return new Radar(
                config.getBoolean("radar.default-on", false),
                config.getDouble("radar.radius", 48.0d),
                Duration.ofMillis(config.getLong("radar.interval-ms", 3000L)),
                config.getBoolean("radar.action-bar", true));
    }

    private Particles readParticles(HoconConfig config) {
        return new Particles(
                Duration.ofMillis(config.getLong("particles.interval-ms", 500L)),
                config.getDouble("particles.radius", 24.0d),
                config.getInt("particles.max-eggs-per-player", 8));
    }

    private Economy readEconomy(HoconConfig config) {
        return new Economy(Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L)));
    }

    private Menus readMenus(HoconConfig config) {
        return new Menus(
                config.getInt("menu.leaderboard.size", 10), config.getBoolean("menu.collection.hide-missing", false));
    }

    private EggRules readRules(HoconConfig config) {
        List<Milestone> ladder = new ArrayList<>();
        for (String name : config.keys("milestones")) {
            String base = "milestones." + name + ".";
            int at = config.getInt(base + "at", 0);
            if (at < 1) {
                throw new IllegalArgumentException("milestones." + name + ".at must be at least 1, got: " + at);
            }
            ladder.add(new Milestone(at, readReward(config, base), config.getBoolean(base + "broadcast", false)));
        }
        Completion completion =
                new Completion(readReward(config, "completion."), config.getBoolean("completion.broadcast", true));
        return new EggRules(new MilestoneLadder(ladder), completion);
    }

    private Reward readReward(HoconConfig config, String base) {
        return new Reward(
                RewardMoney.read(config.getList(base + "money", String.class), base + "money"),
                config.getList(base + "commands", String.class));
    }

    private static void requirePositive(String path, double value) {
        if (!(value > 0.0d) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(path + " must be a positive number, got: " + value);
        }
    }

    private static void requirePositive(String path, Duration value) {
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(path + " must be positive, got: " + value);
        }
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
