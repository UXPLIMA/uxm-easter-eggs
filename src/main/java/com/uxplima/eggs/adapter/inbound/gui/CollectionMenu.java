package com.uxplima.eggs.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.minimessage.MiniMessage;

import com.uxplima.eggs.adapter.inbound.TypeNames;
import com.uxplima.eggs.adapter.outbound.PluginSettings;
import com.uxplima.eggs.application.ViewProgress;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.message.Messages;

public final class CollectionMenu {

    public static final String MENU = "collection";

    public static final int ROWS = 6;

    private static final MiniMessage MARKUP = MiniMessage.miniMessage();

    private static final String HIDDEN_ICON = "hidden_icon";

    private static final String PLAIN_HEAD = "plain_head";

    private final Windows windows;
    private final PluginSettings settings;
    private final Messages messages;
    private final ViewProgress progress;

    public CollectionMenu(
            MenuBindings bindings, Windows windows, PluginSettings settings, Messages messages, ViewProgress progress) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.progress = Objects.requireNonNull(progress, "progress");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("eggs:types", this::types);
        registerTypeValues(bindings);
        registerSummaryValues(bindings);
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    private List<Rows.TypeRow> types(MenuContext context) {
        boolean hide = settings.current().menus().hideMissing();
        List<Rows.TypeRow> rows = new ArrayList<>();
        for (ViewProgress.ByType row : progress.byType(context.viewer().getUniqueId())) {
            rows.add(new Rows.TypeRow(rows.size(), row, hide && row.found() == 0));
        }
        return List.copyOf(rows);
    }

    private void registerTypeValues(MenuBindings bindings) {
        bindings.placeholder(
                "type", context -> ofType(context, row -> TypeNames.of(messages, context.viewer(), row.type())));
        bindings.placeholder(
                "type_id", context -> ofType(context, row -> row.type().id().value()));
        bindings.placeholder("type_icon", CollectionMenu::icon);
        bindings.placeholder(
                "type_found",
                context -> ofType(context, row -> text(row.progress().found())));
        bindings.placeholder(
                "type_total",
                context -> ofType(context, row -> text(row.progress().total())));
        bindings.placeholder(
                "type_complete",
                context -> ofType(context, row -> String.valueOf(row.progress().complete())));
        bindings.placeholder("type_state", context -> word(context, CollectionMenu::stateOf));
        bindings.placeholder("type_action", context -> word(context, CollectionMenu::actionOf));
    }

    private void registerSummaryValues(MenuBindings bindings) {
        bindings.placeholder("found", context -> text(summary(context).found()));
        bindings.placeholder("total", context -> text(summary(context).total()));
        bindings.placeholder("percent", context -> text(summary(context).percent()));
    }

    private ViewProgress.Snapshot summary(MenuContext context) {
        return progress.of(context.viewer().getUniqueId());
    }

    private static String icon(MenuContext context) {
        Optional<Rows.TypeRow> row = Rows.typeRowOf(context);
        if (row.isEmpty()) {
            return "";
        }
        if (row.get().hidden()) {
            return Rows.local(context, HIDDEN_ICON);
        }
        return Rows.head(context, row.get().type().texture(), row.get().type().icon(), PLAIN_HEAD);
    }

    private String word(MenuContext context, Function<Rows.TypeRow, Keys> of) {
        return Rows.typeRowOf(context)
                .map(row -> MARKUP.serialize(messages.render(context.viewer(), of.apply(row))))
                .orElse("");
    }

    private static String ofType(MenuContext context, Function<Rows.TypeRow, String> of) {
        return Rows.typeRowOf(context).map(of).orElse("");
    }

    static Keys stateOf(Rows.TypeRow row) {
        if (row.progress().found() == 0) {
            return Keys.MENU_COLLECTION_STATE_MISSING;
        }
        return row.progress().complete() ? Keys.MENU_COLLECTION_STATE_COMPLETE : Keys.MENU_COLLECTION_STATE_PARTIAL;
    }

    static Keys actionOf(Rows.TypeRow row) {
        if (row.progress().found() == 0) {
            return Keys.MENU_COLLECTION_ACTION_MISSING;
        }
        return row.progress().complete() ? Keys.MENU_COLLECTION_ACTION_COMPLETE : Keys.MENU_COLLECTION_ACTION_PARTIAL;
    }

    private static String text(int number) {
        return String.valueOf(number);
    }
}
