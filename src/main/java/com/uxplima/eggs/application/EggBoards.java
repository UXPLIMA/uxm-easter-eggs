package com.uxplima.eggs.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.eggs.domain.BoardKind;
import com.uxplima.uxmlib.board.Board;

public final class EggBoards {

    @FunctionalInterface
    public interface Counter {
        void add(UUID player, Board board, long amount);
    }

    private final Counter counter;

    public EggBoards(Counter counter) {
        this.counter = Objects.requireNonNull(counter, "counter");
    }

    public void found(UUID player) {
        counter.add(Objects.requireNonNull(player, "player"), BoardKind.FOUND.board(), 1);
    }
}
