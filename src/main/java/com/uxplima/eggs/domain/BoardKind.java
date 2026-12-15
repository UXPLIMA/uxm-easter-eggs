package com.uxplima.eggs.domain;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.uxmlib.board.Board;

public enum BoardKind {
    FOUND("found");

    private final String word;

    BoardKind(String word) {
        this.word = word;
    }

    public Board board() {
        return Boards.FOUND;
    }

    public String word() {
        return word;
    }

    public static Optional<BoardKind> byWord(String word) {
        Objects.requireNonNull(word, "word");
        return Arrays.stream(values()).filter(kind -> kind.word.equals(word)).findFirst();
    }

    private static final class Boards {

        static final Board FOUND = Board.counter("found");

        private Boards() {}
    }
}
