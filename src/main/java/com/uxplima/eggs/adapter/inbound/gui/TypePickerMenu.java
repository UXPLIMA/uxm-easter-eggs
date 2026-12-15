package com.uxplima.eggs.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import org.bukkit.entity.Player;

import com.uxplima.eggs.adapter.inbound.TypeNames;
import com.uxplima.eggs.application.PlaceEgg;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.application.port.EggTypes;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggType;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class TypePickerMenu {

    public static final String MENU = "picker";

    public static final int ROWS = 6;

    private static final String PLAIN_HEAD = "plain_head";

    private final Windows windows;
    private final EggTypes types;
    private final PlaceEgg placeEgg;
    private final Messages messages;

    public TypePickerMenu(
            MenuBindings bindings, Windows windows, EggTypes types, PlaceEgg placeEgg, Messages messages) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.types = Objects.requireNonNull(types, "types");
        this.placeEgg = Objects.requireNonNull(placeEgg, "placeEgg");
        this.messages = Objects.requireNonNull(messages, "messages");

        Objects.requireNonNull(bindings, "bindings");
        bindings.list("eggs:pick-types", this::rows);
        bindings.condition("eggs:no-types", this::noTypes);
        bindings.action("eggs:place", this::place);
        registerPickValues(bindings);
    }

    public void open(Player admin, EggPosition target) {
        Objects.requireNonNull(admin, "admin");
        Objects.requireNonNull(target, "target");
        windows.open(admin, MENU, new Rows.Target(target));
    }

    private List<Rows.PickRow> rows(MenuContext context) {
        List<Rows.PickRow> rows = new ArrayList<>();
        for (EggType type : types.all()) {
            rows.add(new Rows.PickRow(rows.size(), type));
        }
        return List.copyOf(rows);
    }

    private boolean noTypes(MenuContext context, Map<String, String> arguments) {
        return types.all().isEmpty();
    }

    private void place(MenuActionContext context) {
        Rows.PickRow row = Rows.pickRowOf(context.context()).orElse(null);
        if (row == null) {
            return;
        }
        Player admin = context.player();
        EggPosition target = context.subject(Rows.Target.class).position();
        admin.closeInventory();
        switch (placeEgg.run(row.type().id(), target)) {
            case PlaceEgg.Outcome.Placed placed ->
                messages.send(
                        admin,
                        Keys.ADMIN_PLACED,
                        Text.placeholder("type", row.type().id().value()),
                        Text.placeholder("id", placed.placement().id().shortForm()),
                        Text.placeholder("x", text(target.x())),
                        Text.placeholder("y", text(target.y())),
                        Text.placeholder("z", text(target.z())));
            case PlaceEgg.Outcome.Occupied occupied ->
                messages.send(
                        admin,
                        Keys.ADMIN_OCCUPIED,
                        Text.placeholder("id", occupied.existing().id().shortForm()));
            case PlaceEgg.Outcome.UnknownType unknown ->
                messages.send(
                        admin,
                        Keys.ADMIN_TYPE_UNKNOWN,
                        Text.placeholder("type", unknown.type().value()));
        }
    }

    private void registerPickValues(MenuBindings bindings) {
        bindings.placeholder(
                "pick_type", context -> ofRow(context, row -> TypeNames.of(messages, context.viewer(), row.type())));
        bindings.placeholder(
                "pick_id", context -> ofRow(context, row -> row.type().id().value()));
        bindings.placeholder(
                "pick_icon",
                context -> ofRow(
                        context,
                        row -> Rows.head(
                                context, row.type().texture(), row.type().icon(), PLAIN_HEAD)));
    }

    private static String ofRow(MenuContext context, Function<Rows.PickRow, String> of) {
        return Rows.pickRowOf(context).map(of).orElse("");
    }

    private static String text(int number) {
        return String.valueOf(number);
    }
}
