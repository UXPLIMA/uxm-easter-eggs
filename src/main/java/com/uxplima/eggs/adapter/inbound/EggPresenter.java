package com.uxplima.eggs.adapter.inbound;

import java.util.Objects;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.eggs.adapter.outbound.PluginSettings;
import com.uxplima.eggs.application.FindEgg;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.eggs.domain.Milestone;
import com.uxplima.uxmlib.common.Durations;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class EggPresenter {

    private final Messages messages;
    private final PluginSettings settings;
    private final EggMoments moments;

    public EggPresenter(Messages messages, PluginSettings settings, EggMoments moments) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.moments = Objects.requireNonNull(moments, "moments");
    }

    public void show(Player player, FindEgg.Outcome outcome) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(outcome, "outcome");

        switch (outcome) {
            case FindEgg.Outcome.UnknownType ignored -> messages.send(player, Keys.EGG_UNKNOWN_TYPE);
            case FindEgg.Outcome.AlreadyFound ignored -> messages.send(player, Keys.EGG_ALREADY_FOUND);
            case FindEgg.Outcome.Cooling cooling ->
                messages.send(
                        player, Keys.EGG_COOLING, Text.placeholder("time", Durations.format(cooling.remaining())));
            case FindEgg.Outcome.Found found -> showFound(player, found);
        }
    }

    private void showFound(Player player, FindEgg.Outcome.Found found) {
        EggType type = found.type();
        moments.fire(
                player,
                type.effects(),
                Text.placeholder("player", player.getName()),
                Text.parsed("type", TypeNames.of(messages, player, type)),
                Text.placeholder("found", String.valueOf(found.foundCount())),
                Text.placeholder("total", String.valueOf(found.total())));

        if (found.firstTime() && settings.current().announceProgress()) {
            moments.fire(
                    player,
                    settings.current().effects().progress(),
                    Text.placeholder("found", String.valueOf(found.foundCount())),
                    Text.placeholder("total", String.valueOf(found.total())));
        }

        for (Milestone milestone : found.milestones()) {
            TagResolver count = Text.placeholder("count", String.valueOf(milestone.at()));
            moments.fire(player, settings.current().effects().milestone(), count);
            if (milestone.broadcast()) {
                moments.fire(
                        player,
                        settings.current().effects().milestoneBroadcast(),
                        Text.placeholder("player", player.getName()),
                        count);
            }
        }

        if (found.completed()) {
            moments.fire(player, settings.current().effects().completion());
            if (settings.current().rules().completion().broadcast()) {
                moments.fire(
                        player,
                        settings.current().effects().completionBroadcast(),
                        Text.placeholder("player", player.getName()));
            }
        }
    }
}
