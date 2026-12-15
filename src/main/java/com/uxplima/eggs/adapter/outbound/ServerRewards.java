package com.uxplima.eggs.adapter.outbound;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.eggs.application.port.Rewards;
import com.uxplima.eggs.domain.MoneyGrant;
import com.uxplima.eggs.domain.Reward;
import com.uxplima.uxmlib.condition.Wallet;
import com.uxplima.uxmlib.condition.action.NameFill;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class ServerRewards implements Rewards {

    private final Server server;
    private final Scheduler scheduler;
    private final Wallet wallet;
    private final Logger logger;

    public ServerRewards(Server server, Scheduler scheduler, Wallet wallet, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void grant(UUID player, Reward reward) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(reward, "reward");
        if (reward.isEmpty()) {
            return;
        }
        payMoney(player, reward);
        runCommands(player, reward);
    }

    private void payMoney(UUID player, Reward reward) {
        if (!reward.paysMoney()) {
            return;
        }
        org.bukkit.entity.@Nullable Player online = server.getPlayer(player);
        if (online == null) {
            logger.warn("Cannot pay a reward to {}: they are no longer on this server", player);
            return;
        }
        scheduler.entity(online, () -> {
            for (MoneyGrant grant : reward.money()) {
                pay(online, grant);
            }
        });
    }

    private void pay(Player online, MoneyGrant grant) {
        try {
            if (!wallet.deposit(online, grant.backend(), grant.amount().doubleValue())) {
                logger.warn(
                        "Nothing was paid to {}: the {} economy refused {}",
                        online.getName(),
                        grant.backend(),
                        grant.amount());
            }
        } catch (RuntimeException economyFailed) {
            logger.warn("The {} economy threw while paying {}", grant.backend(), online.getName(), economyFailed);
        }
    }

    private void runCommands(UUID player, Reward reward) {
        if (reward.commands().isEmpty()) {
            return;
        }
        @Nullable String name = nameOf(player);
        if (name == null) {
            logger.warn("Cannot run a reward command for {}: the server does not know their name", player);
            return;
        }
        for (String template : reward.commands()) {
            Optional<String> named = NameFill.into(template, name);
            if (named.isEmpty()) {
                logger.warn(
                        "{} is not a name an account can have, so this reward command was skipped: {}", name, template);
                continue;
            }
            String line = named.get().trim();
            if (line.isEmpty()) {
                continue;
            }
            scheduler.global(() -> dispatch(line));
        }
    }

    private void dispatch(String line) {
        try {
            server.dispatchCommand(server.getConsoleSender(), line);
        } catch (RuntimeException commandFailed) {
            logger.warn("The reward command failed: {}", line, commandFailed);
        }
    }

    private @Nullable String nameOf(UUID player) {
        org.bukkit.entity.@Nullable Player online = server.getPlayer(player);
        if (online != null) {
            return online.getName();
        }
        return server.getOfflinePlayer(player).getName();
    }
}
