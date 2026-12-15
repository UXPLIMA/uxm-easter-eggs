package com.uxplima.eggs.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

class EggRulesTest {

    private static Milestone at(int count) {
        return new Milestone(count, Reward.NOTHING, false);
    }

    @Test
    void aStepCrossesEveryMilestoneItPassesAndNoOther() {
        MilestoneLadder ladder = new MilestoneLadder(List.of(at(10), at(1), at(5)));

        assertThat(ladder.crossed(0, 5)).extracting(Milestone::at).containsExactly(1, 5);
        assertThat(ladder.crossed(5, 9)).isEmpty();
        assertThat(ladder.crossed(5, 5)).isEmpty();
        assertThatThrownBy(() -> new MilestoneLadder(List.of(at(3), at(3))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void twoEggsCannotShareABlock() {
        EggMap map = new EggMap();
        EggPosition spot = new EggPosition("world", 1, 64, 1);

        assertThat(map.add(EggPlacement.of(EggTypeId.of("gold"), spot))).isTrue();
        assertThat(map.add(EggPlacement.of(EggTypeId.of("silver"), spot))).isFalse();
        assertThat(map.size()).isEqualTo(1);
    }

    @Test
    void nearbyEggsAreThoseInsideTheRadiusInTheSameWorld() {
        EggMap map = EggMap.of(List.of(
                EggPlacement.of(EggTypeId.of("a"), new EggPosition("world", 0, 64, 0)),
                EggPlacement.of(EggTypeId.of("b"), new EggPosition("world", 40, 64, 0)),
                EggPlacement.of(EggTypeId.of("c"), new EggPosition("nether", 0, 64, 0))));

        assertThat(map.near("world", 0.5, 64.5, 0.5, 10))
                .extracting(egg -> egg.type().value())
                .containsExactly("a");
    }
}
