package com.uxplima.eggs.adapter.outbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.uxplima.eggs.domain.MoneyGrant;

public final class RewardMoney {

    private RewardMoney() {}

    public static List<MoneyGrant> read(List<String> written, String setting) {
        Objects.requireNonNull(written, "written");
        Objects.requireNonNull(setting, "setting");
        List<MoneyGrant> grants = new ArrayList<>(written.size());
        for (String line : written) {
            if (line.isBlank()) {
                continue;
            }
            try {
                grants.add(MoneyGrant.parse(line));
            } catch (IllegalArgumentException unreadable) {
                throw new IllegalArgumentException(setting + ": " + unreadable.getMessage(), unreadable);
            }
        }
        return List.copyOf(grants);
    }
}
