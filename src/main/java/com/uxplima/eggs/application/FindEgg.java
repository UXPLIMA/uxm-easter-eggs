package com.uxplima.eggs.application;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.application.port.Rewards;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggRules;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.FindRule;
import com.uxplima.eggs.domain.FindVerdict;
import com.uxplima.eggs.domain.Milestone;
import com.uxplima.eggs.domain.PlayerProgress;
import com.uxplima.eggs.domain.Reward;

public final class FindEgg {

    public sealed interface Outcome {

        record Found(
                EggPlacement placement,
                EggType type,
                boolean firstTime,
                int foundCount,
                int total,
                List<Milestone> milestones,
                boolean completed)
                implements Outcome {

            public Found {
                Objects.requireNonNull(placement, "placement");
                Objects.requireNonNull(type, "type");
                Objects.requireNonNull(milestones, "milestones");
                milestones = List.copyOf(milestones);
            }
        }

        record AlreadyFound(EggPlacement placement, EggType type) implements Outcome {}

        record Cooling(EggPlacement placement, EggType type, Duration remaining) implements Outcome {}

        record UnknownType(EggPlacement placement) implements Outcome {}
    }

    private final EggTypes types;
    private final EggPlacements placements;
    private final PlayerProgressStore progress;
    private final Rewards rewards;
    private final EggBoards boards;
    private final Supplier<EggRules> rules;

    public FindEgg(
            EggTypes types,
            EggPlacements placements,
            PlayerProgressStore progress,
            Rewards rewards,
            EggBoards boards,
            Supplier<EggRules> rules) {
        this.types = Objects.requireNonNull(types, "types");
        this.placements = Objects.requireNonNull(placements, "placements");
        this.progress = Objects.requireNonNull(progress, "progress");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.boards = Objects.requireNonNull(boards, "boards");
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    public Outcome run(UUID player, EggPlacement placement, Instant now) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(placement, "placement");
        Objects.requireNonNull(now, "now");

        Optional<EggType> type = types.find(placement.type());
        if (type.isEmpty()) {
            return new Outcome.UnknownType(placement);
        }
        EggType found = type.get();

        PlayerProgress before = progress.of(player);
        FindVerdict verdict = FindRule.decide(found, before.lastFound(placement.id()), now);

        return switch (verdict) {
            case FindVerdict.AlreadyFound ignored -> new Outcome.AlreadyFound(placement, found);
            case FindVerdict.Cooling cooling -> new Outcome.Cooling(placement, found, cooling.remaining());
            case FindVerdict.FirstFind ignored -> pay(player, placement, found, before, now, true);
            case FindVerdict.RepeatFind ignored -> pay(player, placement, found, before, now, false);
        };
    }

    private Outcome pay(
            UUID player, EggPlacement placement, EggType type, PlayerProgress before, Instant now, boolean firstTime) {

        progress.record(player, placement.id(), now);
        rewards.grant(player, type.reward());
        if (firstTime) {
            boards.found(player);
        }

        int total = placements.total();
        int countBefore = before.foundCount();
        int countAfter = firstTime ? countBefore + 1 : countBefore;

        EggRules current = rules.get();
        List<Milestone> crossed = current.milestones().crossed(countBefore, countAfter);
        for (Milestone milestone : crossed) {
            rewards.grant(player, milestone.reward());
        }

        boolean completed = total > 0 && countBefore < total && countAfter >= total;
        if (completed) {
            Reward prize = current.completion().reward();
            if (!prize.isEmpty()) {
                rewards.grant(player, prize);
            }
        }
        return new Outcome.Found(placement, type, firstTime, countAfter, total, crossed, completed);
    }
}
