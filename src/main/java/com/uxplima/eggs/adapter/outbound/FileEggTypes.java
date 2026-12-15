package com.uxplima.eggs.adapter.outbound;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.EggTypeId;
import com.uxplima.eggs.domain.ParticleSpec;
import com.uxplima.eggs.domain.Reward;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.config.HoconConfig;
import org.slf4j.Logger;

public final class FileEggTypes implements EggTypes {

    private static final String SUFFIX = ".conf";

    private final Path directory;
    private final UnaryOperator<String> style;
    private final Logger logger;

    private volatile Map<EggTypeId, EggType> loaded;

    public FileEggTypes(Path directory, UnaryOperator<String> style, Logger logger) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.style = Objects.requireNonNull(style, "style");
        this.logger = Objects.requireNonNull(logger, "logger");
        this.loaded = read();
    }

    @Override
    public Optional<EggType> find(EggTypeId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(loaded.get(id));
    }

    @Override
    public List<EggType> all() {
        return List.copyOf(loaded.values());
    }

    public void reload() {
        this.loaded = read();
    }

    private Map<EggTypeId, EggType> read() {
        if (!Files.isDirectory(directory)) {
            logger.warn("The egg type directory {} is missing. No egg type is loaded.", directory);
            return Map.of();
        }

        List<Path> files = new ArrayList<>();
        try (Stream<Path> entries = Files.list(directory)) {
            entries.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName()
                            .toString()
                            .toLowerCase(Locale.ROOT)
                            .endsWith(SUFFIX))
                    .sorted()
                    .forEach(files::add);
        } catch (IOException unreadableDirectory) {
            logger.warn("Cannot list the egg type directory {}", directory, unreadableDirectory);
            return Map.of();
        }

        Map<EggTypeId, EggType> types = new LinkedHashMap<>();
        for (Path file : files) {
            String name = file.getFileName().toString();
            String bare = name.substring(0, name.length() - SUFFIX.length());
            if (!EggTypeId.isValid(bare)) {
                logger.warn(
                        "Skipping the egg type file {}: a type name holds lower-case letters, digits,"
                                + " hyphens and underscores only.",
                        name);
                continue;
            }
            try {
                EggType type = readType(EggTypeId.of(bare), file);
                types.put(type.id(), type);
            } catch (RuntimeException badFile) {
                logger.warn("Skipping the egg type file {}: {}", name, badFile.getMessage(), badFile);
            }
        }
        logger.info("Loaded {} egg types from {}", types.size(), directory);
        return Map.copyOf(types);
    }

    private EggType readType(EggTypeId id, Path file) {
        HoconConfig config = HoconConfig.load(file);
        return new EggType(
                id,
                style.apply(config.getString("display-name", id.value())),
                config.getString("texture", ""),
                config.getString("icon", ""),
                readCooldown(config, id),
                new Reward(
                        RewardMoney.read(config.getList("reward.money", String.class), "reward.money"),
                        config.getList("reward.commands", String.class)),
                readParticle(config),
                readEffects(config, id));
    }

    private Optional<Duration> readCooldown(HoconConfig config, EggTypeId id) {
        String raw = config.getString("cooldown", "").trim();
        if (raw.isEmpty()) {
            return Optional.empty();
        }
        Optional<Duration> parsed = Durations.tryParse(raw);
        if (parsed.isEmpty()) {
            logger.warn("The egg type {} has an unreadable cooldown {}. It will be found once only.", id, raw);
            return Optional.empty();
        }
        return parsed.filter(wait -> !wait.isZero() && !wait.isNegative());
    }

    private ParticleSpec readParticle(HoconConfig config) {
        String name = config.getString("particle.name", "").trim();
        if (name.isEmpty()) {
            return ParticleSpec.NONE;
        }
        return new ParticleSpec(
                name,
                config.getInt("particle.count", 3),
                config.getDouble("particle.spread", 0.2d),
                config.getDouble("particle.speed", 0.0d),
                config.getDouble("particle.height", 0.8d));
    }

    private List<String> readEffects(HoconConfig config, EggTypeId id) {
        if (!config.nodeAt("effects").virtual()) {
            return List.copyOf(config.getList("effects", String.class));
        }
        if (!config.nodeAt("feedback").virtual()) {
            return foldedFeedback(config, id);
        }
        return List.of();
    }

    private List<String> foldedFeedback(HoconConfig config, EggTypeId id) {
        List<String> folded = new ArrayList<>();
        String sound = config.getString("feedback.sound", "").trim();
        if (!sound.isBlank()) {
            folded.add("[sound] %s %s %s"
                    .formatted(
                            sound,
                            config.getDouble("feedback.volume", 1.0d),
                            config.getDouble("feedback.pitch", 1.0d)));
        }
        addIfWritten(folded, "[message] ", config.getString("feedback.chat", ""));
        addIfWritten(folded, "[actionbar] ", config.getString("feedback.action-bar", ""));
        String title = config.getString("feedback.title", "");
        String subtitle = config.getString("feedback.subtitle", "");
        if (!title.isBlank() || !subtitle.isBlank()) {
            folded.add("[subtitle] %s | %s %s %s %s"
                    .formatted(
                            title,
                            subtitle,
                            seconds(config, "feedback.fade-in-ms", 300L),
                            seconds(config, "feedback.stay-ms", 2000L),
                            seconds(config, "feedback.fade-out-ms", 500L)));
        }
        logger.warn(
                "The type '{}' still writes a feedback block. It was read as an effects list this time."
                        + " Write it as 'effects = {}' to keep it, because the block goes away.",
                id.value(),
                folded);
        return List.copyOf(folded);
    }

    private void addIfWritten(List<String> folded, String verb, String written) {
        if (!written.isBlank()) {
            folded.add(verb + written);
        }
    }

    private static String seconds(HoconConfig config, String path, long fallback) {
        return String.valueOf(Duration.ofMillis(config.getLong(path, fallback)).toMillis() / 1000.0d);
    }
}
