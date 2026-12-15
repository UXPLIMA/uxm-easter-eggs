package com.uxplima.eggs.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.eggs.application.RemoveEgg;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

public final class AdminEggMenu {

    public static final String MENU = "admin";

    public static final int ROWS = 6;

    private static final String PLAIN_HEAD = "plain_head";

    private final Server server;
    private final Windows windows;
    private final Messages messages;
    private final EggPlacements placements;
    private final EggTypes types;
    private final RemoveEgg removeEgg;

    public AdminEggMenu(
            MenuBindings bindings,
            Server server,
            Windows windows,
            Messages messages,
            EggPlacements placements,
            EggTypes types,
            RemoveEgg removeEgg) {
        this.server = Objects.requireNonNull(server, "server");
        this.windows = Objects.requireNonNull(windows, "windows");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.placements = Objects.requireNonNull(placements, "placements");
        this.types = Objects.requireNonNull(types, "types");
        this.removeEgg = Objects.requireNonNull(removeEgg, "removeEgg");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("eggs:placements", this::rows);
        bindings.condition("eggs:no-eggs", this::noEggs);
        bindings.action("eggs:teleport", this::teleport);
        bindings.action("eggs:remove", this::remove);
        registerEggValues(bindings);
    }

    public void open(Player admin) {
        Objects.requireNonNull(admin, "admin");
        windows.open(admin, MENU, null);
    }

    private List<Rows.PlacementRow> rows(MenuContext context) {
        List<Rows.PlacementRow> rows = new ArrayList<>();
        for (EggPlacement placement : placements.all()) {
            Optional<EggType> type = types.find(placement.type());
            rows.add(new Rows.PlacementRow(
                    rows.size(),
                    placement,
                    type.map(EggType::texture).orElse(""),
                    type.map(EggType::icon).orElse("")));
        }
        return List.copyOf(rows);
    }

    private boolean noEggs(MenuContext context, Map<String, String> arguments) {
        return placements.all().isEmpty();
    }

    private void remove(MenuActionContext context) {
        Rows.PlacementRow row = Rows.placementRowOf(context.context()).orElse(null);
        if (row == null) {
            return;
        }
        Player admin = context.player();
        switch (removeEgg.byId(row.placement().id())) {
            case RemoveEgg.Outcome.Removed removed ->
                messages.send(
                        admin,
                        Keys.ADMIN_REMOVED,
                        Text.placeholder("id", removed.placement().id().shortForm()));
            case RemoveEgg.Outcome.NotFound ignored -> messages.send(admin, Keys.ADMIN_NOT_FOUND);
        }
        open(admin);
    }

    @SuppressWarnings("FutureReturnValueIgnored")
    private void teleport(MenuActionContext context) {
        Rows.PlacementRow row = Rows.placementRowOf(context.context()).orElse(null);
        if (row == null) {
            return;
        }
        Player admin = context.player();
        EggPosition position = row.placement().position();
        @Nullable World world = server.getWorld(position.world());
        if (world == null) {
            messages.send(admin, Keys.ADMIN_WORLD_MISSING, Text.placeholder("world", position.world()));
            return;
        }
        admin.closeInventory();
        admin.teleportAsync(new Location(world, position.centreX(), position.y() + 1.0d, position.centreZ()));
        messages.send(
                admin,
                Keys.ADMIN_TELEPORTED,
                Text.placeholder("id", row.placement().id().shortForm()));
    }

    public String typeName(net.kyori.adventure.audience.Audience viewer, com.uxplima.eggs.domain.EggTypeId type) {
        return types.find(type)
                .map(found -> com.uxplima.eggs.adapter.inbound.TypeNames.of(messages, viewer, found))
                .orElse(type.value());
    }

    private void registerEggValues(MenuBindings bindings) {
        bindings.placeholder(
                "egg_type",
                context -> ofRow(
                        context,
                        row -> com.uxplima.uxmlib.text.Text.plain(com.uxplima.uxmlib.text.Text.mini(
                                typeName(context.viewer(), row.placement().type())))));
        bindings.placeholder(
                "egg_id", context -> ofRow(context, row -> row.placement().id().shortForm()));
        bindings.placeholder("egg_position", context -> ofRow(context, row -> text(row.index())));
        bindings.placeholder(
                "egg_world", context -> ofRow(context, row -> position(row).world()));
        bindings.placeholder(
                "egg_x", context -> ofRow(context, row -> text(position(row).x())));
        bindings.placeholder(
                "egg_y", context -> ofRow(context, row -> text(position(row).y())));
        bindings.placeholder(
                "egg_z", context -> ofRow(context, row -> text(position(row).z())));
        bindings.placeholder(
                "egg_icon",
                context -> ofRow(context, row -> Rows.head(context, row.texture(), row.icon(), PLAIN_HEAD)));
    }

    private static EggPosition position(Rows.PlacementRow row) {
        return row.placement().position();
    }

    private static String ofRow(MenuContext context, Function<Rows.PlacementRow, String> of) {
        return Rows.placementRowOf(context).map(of).orElse("");
    }

    private static String text(int number) {
        return String.valueOf(number);
    }
}
