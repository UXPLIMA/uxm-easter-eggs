package com.uxplima.eggs.domain;

import java.util.List;
import java.util.Objects;

public record Reward(List<MoneyGrant> money, List<String> commands) {

    public static final Reward NOTHING = new Reward(List.of(), List.of());

    public Reward {
        Objects.requireNonNull(money, "money");
        Objects.requireNonNull(commands, "commands");
        money = List.copyOf(money);
        commands = List.copyOf(commands);
    }

    public boolean isEmpty() {
        return money.isEmpty() && commands.isEmpty();
    }

    public boolean paysMoney() {
        return !money.isEmpty();
    }
}
