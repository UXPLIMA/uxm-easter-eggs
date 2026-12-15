package com.uxplima.eggs.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.application.port.PlayerProgressStore;
import com.uxplima.eggs.domain.Completion;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggMap;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggRules;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.EggTypeId;
import com.uxplima.eggs.domain.Milestone;
import com.uxplima.eggs.domain.MilestoneLadder;
import com.uxplima.eggs.domain.ParticleSpec;
import com.uxplima.eggs.domain.PlayerProgress;
import com.uxplima.eggs.domain.Reward;
import com.uxplima.eggs.domain.Standing;
import org.junit.jupiter.api.Test;

class FindEggTest {

    private static final Instant NOW = Instant.parse("2030-04-01T12:00:00Z");
    private static final Reward EGG_PRIZE = new Reward(List.of(), List.of("give %player% emerald 1"));
    private static final Reward FIVE = new Reward(List.of(), List.of("say five"));
    private static final Reward ALL = new Reward(List.of(), List.of("say all"));

    private final UUID alex = UUID.randomUUID();
    private final EggMap map = new EggMap();
    private final Progress progress = new Progress();
    private final List<Reward> granted = new ArrayList<>();
    private final List<String> counted = new ArrayList<>();
    private final Map<EggTypeId, EggType> types = new HashMap<>();
    private EggRules rules = EggRules.NOTHING;

    private EggType type(String id, Optional<Duration> cooldown) {
        EggType type = new EggType(EggTypeId.of(id), id, "texture", cooldown, EGG_PRIZE, ParticleSpec.NONE, List.of());
        types.put(type.id(), type);
        return type;
    }

    private EggPlacement place(EggType type, int x) {
        EggPlacement placement = EggPlacement.of(type.id(), new EggPosition("world", x, 64, 0));
        map.add(placement);
        return placement;
    }

    private FindEgg findEgg() {
        EggTypes eggTypes = new EggTypes() {
            @Override
            public Optional<EggType> find(EggTypeId id) {
                return Optional.ofNullable(types.get(id));
            }

            @Override
            public List<EggType> all() {
                return List.copyOf(types.values());
            }
        };
        return new FindEgg(
                eggTypes,
                new MapPlacements(map),
                progress,
                (player, reward) -> granted.add(reward),
                new EggBoards((player, board, amount) -> counted.add(board.word())),
                () -> rules);
    }

    @Test
    void aFirstFindPaysAndCounts() {
        EggType gold = type("gold", Optional.empty());
        EggPlacement egg = place(gold, 0);
        place(gold, 1);

        FindEgg.Outcome outcome = findEgg().run(alex, egg, NOW);

        assertThat(outcome).isInstanceOfSatisfying(FindEgg.Outcome.Found.class, found -> {
            assertThat(found.firstTime()).isTrue();
            assertThat(found.foundCount()).isEqualTo(1);
            assertThat(found.total()).isEqualTo(2);
            assertThat(found.completed()).isFalse();
        });
        assertThat(granted).containsExactly(EGG_PRIZE);
        assertThat(counted).as("a find counts on the found board").containsExactly("found");
    }

    @Test
    void anEggWithoutACooldownIsFoundOnce() {
        EggPlacement egg = place(type("gold", Optional.empty()), 0);
        FindEgg find = findEgg();
        find.run(alex, egg, NOW);

        assertThat(find.run(alex, egg, NOW.plus(Duration.ofDays(30)))).isInstanceOf(FindEgg.Outcome.AlreadyFound.class);
        assertThat(granted).hasSize(1);
    }

    @Test
    void aCoolingEggPaysAgainAfterItsWaitButCountsOnce() {
        EggPlacement egg = place(type("daily", Optional.of(Duration.ofHours(1))), 0);
        FindEgg find = findEgg();
        find.run(alex, egg, NOW);

        assertThat(find.run(alex, egg, NOW.plus(Duration.ofMinutes(59))))
                .isInstanceOfSatisfying(
                        FindEgg.Outcome.Cooling.class,
                        cooling -> assertThat(cooling.remaining()).isEqualTo(Duration.ofMinutes(1)));
        assertThat(find.run(alex, egg, NOW.plus(Duration.ofHours(1))))
                .isInstanceOfSatisfying(FindEgg.Outcome.Found.class, found -> {
                    assertThat(found.firstTime()).isFalse();
                    assertThat(found.foundCount()).isEqualTo(1);
                });
        assertThat(granted).hasSize(2);
    }

    @Test
    void crossingAMilestoneAndFindingTheLastEggPayTheirPrizesOnce() {
        EggType gold = type("gold", Optional.of(Duration.ofMinutes(1)));
        EggPlacement first = place(gold, 0);
        EggPlacement second = place(gold, 1);
        rules = new EggRules(new MilestoneLadder(List.of(new Milestone(1, FIVE, false))), new Completion(ALL, true));
        FindEgg find = findEgg();

        find.run(alex, first, NOW);
        FindEgg.Outcome last = find.run(alex, second, NOW);
        find.run(alex, second, NOW.plus(Duration.ofMinutes(5)));

        assertThat(last)
                .isInstanceOfSatisfying(
                        FindEgg.Outcome.Found.class,
                        found -> assertThat(found.completed()).isTrue());
        assertThat(granted).containsExactly(EGG_PRIZE, FIVE, EGG_PRIZE, ALL, EGG_PRIZE);
    }

    @Test
    void anEggOfATypeThatWasRemovedPaysNothing() {
        EggPlacement orphan = EggPlacement.of(EggTypeId.of("gone"), new EggPosition("world", 0, 64, 0));

        assertThat(findEgg().run(alex, orphan, NOW)).isInstanceOf(FindEgg.Outcome.UnknownType.class);
        assertThat(granted).isEmpty();
    }

    private record MapPlacements(EggMap map) implements com.uxplima.eggs.application.port.EggPlacements {
        @Override
        public List<EggPlacement> all() {
            return map.all();
        }

        @Override
        public List<EggPlacement> ofType(EggTypeId type) {
            return map.ofType(type);
        }

        @Override
        public int total() {
            return map.size();
        }

        @Override
        public Optional<EggPlacement> byId(EggId id) {
            return map.byId(id);
        }

        @Override
        public Optional<EggPlacement> at(EggPosition position) {
            return map.at(position);
        }

        @Override
        public List<EggPlacement> near(String world, double x, double y, double z, double radius) {
            return map.near(world, x, y, z, radius);
        }

        @Override
        public boolean add(EggPlacement placement) {
            return map.add(placement);
        }

        @Override
        public boolean replace(EggPlacement placement) {
            return map.replace(placement);
        }

        @Override
        public Optional<EggPlacement> remove(EggId id) {
            return map.remove(id);
        }
    }

    private static final class Progress implements PlayerProgressStore {

        private final Map<UUID, Map<EggId, Instant>> found = new HashMap<>();

        @Override
        public PlayerProgress of(UUID player) {
            return new PlayerProgress(player, found.getOrDefault(player, Map.of()));
        }

        @Override
        public void record(UUID player, EggId egg, Instant when) {
            found.computeIfAbsent(player, ignored -> new HashMap<>()).put(egg, when);
        }

        @Override
        public void forget(EggId egg) {
            found.values().forEach(eggs -> eggs.remove(egg));
        }

        @Override
        public List<Standing> top(int limit) {
            return List.of();
        }

        @Override
        public void erase(UUID player) {
            found.remove(player);
        }
    }
}
