package com.uxplima.eggs.adapter.inbound.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.uxplima.eggs.adapter.inbound.Permissions;
import com.uxplima.eggs.adapter.inbound.gui.AdminEggMenu;
import com.uxplima.eggs.adapter.inbound.gui.TypePickerMenu;
import com.uxplima.eggs.application.EditEgg;
import com.uxplima.eggs.application.ErasePlayer;
import com.uxplima.eggs.application.PlaceEgg;
import com.uxplima.eggs.application.RemoveEgg;
import com.uxplima.eggs.application.message.Keys;
import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.domain.EggId;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;
import com.uxplima.eggs.domain.EggTypeId;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmeastereggs", description = "Administer the easter eggs")
@Permission(Permissions.ADMIN)
public final class AdminCommand {

    public static final String KEY = "uxmeastereggs";

    private static final int REACH = 6;

    private static final String HERE = "here";

    private final PlaceEgg placeEgg;
    private final EditEgg editEgg;
    private final RemoveEgg removeEgg;
    private final EggPlacements placements;
    private final EggArguments arguments;
    private final AdminEggMenu editor;
    private final TypePickerMenu picker;
    private final Messages messages;
    private final Runnable reload;
    private final String version;

    private final Scheduler scheduler;
    private final Supplier<List<HealthCheck>> health;
    private final ErasePlayer erase;

    public AdminCommand(
            PlaceEgg placeEgg,
            EditEgg editEgg,
            RemoveEgg removeEgg,
            EggPlacements placements,
            EggArguments arguments,
            AdminEggMenu editor,
            TypePickerMenu picker,
            Messages messages,
            Runnable reload,
            String version,
            Scheduler scheduler,
            Supplier<List<HealthCheck>> health,
            ErasePlayer erase) {
        this.placeEgg = Objects.requireNonNull(placeEgg, "placeEgg");
        this.editEgg = Objects.requireNonNull(editEgg, "editEgg");
        this.removeEgg = Objects.requireNonNull(removeEgg, "removeEgg");
        this.placements = Objects.requireNonNull(placements, "placements");
        this.arguments = Objects.requireNonNull(arguments, "arguments");
        this.editor = Objects.requireNonNull(editor, "editor");
        this.picker = Objects.requireNonNull(picker, "picker");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.reload = Objects.requireNonNull(reload, "reload");
        this.version = Objects.requireNonNull(version, "version");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.health = Objects.requireNonNull(health, "health");
        this.erase = Objects.requireNonNull(erase, "erase");
    }

    @FromConfig(value = "reset", fallbackName = "reset", description = "Take a player's finds and every board away")
    @Permission("uxmeastereggs.admin.reset")
    public void reset(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        scheduler.async(() -> erase.erase(name)
                .ifPresentOrElse(
                        erased -> messages.send(
                                sender.bukkit(), Keys.ADMIN_PLAYER_RESET, Text.placeholder("player", erased)),
                        () -> messages.send(
                                sender.bukkit(), Keys.ADMIN_PLAYER_UNKNOWN, Text.placeholder("player", name))));
    }

    @Subcommand("")
    @Permission(Permissions.ADMIN)
    public void root(Sender sender) {
        list(sender);
    }

    @FromConfig(value = "create", fallbackName = "create", description = "Put an egg on a block")
    @Permission(Permissions.ADMIN_CREATE)
    public void place(
            Sender sender,
            @Arg(value = "type", optional = true, def = "") @SuggestUsing(EggTypeSuggestions.KEY) String type,
            @Arg(value = "block", optional = true, greedy = true) String block) {

        @Nullable EggPosition target = positionOf(sender, block);
        if (target == null) {
            return;
        }
        @Nullable Player admin = sender.player().orElse(null);
        if (type.isBlank()) {
            if (admin == null) {
                messages.send(sender.bukkit(), Keys.ADMIN_TYPE_NEEDED);
                return;
            }
            picker.open(admin, target);
            return;
        }
        if (!EggTypeId.isValid(type)) {
            messages.send(sender.bukkit(), Keys.ADMIN_TYPE_UNKNOWN, Text.placeholder("type", type));
            return;
        }
        report(sender, target, placeEgg.run(EggTypeId.of(type), target));
    }

    @FromConfig(value = "set", fallbackName = "set", description = "Set one piece of one egg")
    @Permission(Permissions.ADMIN_CREATE)
    public void set(
            Sender sender,
            @Arg("egg") @SuggestUsing(EggIdSuggestions.KEY) String egg,
            @Arg("piece") @SuggestUsing(EggPieceSuggestions.KEY) String piece,
            @Arg(value = "value", greedy = true) String value) {

        Optional<EggPlacement> named = arguments.resolve(egg);
        if (named.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ADMIN_NOT_FOUND);
            return;
        }
        EggId id = named.get().id();
        String written = value.strip();

        switch (piece.toLowerCase(Locale.ROOT)) {
            case "type" -> {
                if (!EggTypeId.isValid(written)) {
                    messages.send(sender.bukkit(), Keys.ADMIN_TYPE_UNKNOWN, Text.placeholder("type", written));
                    return;
                }
                report(sender, editEgg.setType(id, EggTypeId.of(written)));
            }
            case "position" -> {
                @Nullable EggPosition target = positionOf(sender, written);
                if (target != null) {
                    report(sender, editEgg.setPosition(id, target));
                }
            }
            default -> messages.send(sender.bukkit(), Keys.ADMIN_NO_SUCH_PIECE, Text.placeholder("piece", piece));
        }
    }

    @FromConfig(value = "show", fallbackName = "show", description = "Print every piece of one egg")
    @Permission(Permissions.ADMIN_LIST)
    public void show(Sender sender, @Arg("egg") @SuggestUsing(EggIdSuggestions.KEY) String egg) {
        Optional<EggPlacement> named = arguments.resolve(egg);
        if (named.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ADMIN_NOT_FOUND);
            return;
        }
        EggPlacement placement = named.get();
        messages.send(
                sender.bukkit(),
                Keys.ADMIN_SHOW_HEADER,
                Text.placeholder("id", placement.id().shortForm()));
        line(sender, "type", placement.type().value());
        line(sender, "world", placement.position().world());
        line(
                sender,
                "position",
                placement.position().x() + " " + placement.position().y() + " "
                        + placement.position().z());
    }

    @FromConfig(value = "delete", fallbackName = "delete", description = "Take an egg off the map")
    @Permission(Permissions.ADMIN_DELETE)
    public void remove(
            Sender sender,
            @Arg(value = "egg", optional = true, def = "") @SuggestUsing(EggIdSuggestions.KEY) String egg) {

        RemoveEgg.Outcome outcome;
        if (egg.isBlank()) {
            @Nullable Player admin = sender.player().orElse(null);
            if (admin == null) {
                messages.send(sender.bukkit(), Keys.ADMIN_EGG_NEEDED);
                return;
            }
            @Nullable EggPosition target = targetOf(admin);
            if (target == null) {
                messages.send(admin, Keys.ADMIN_LOOK_AT_BLOCK);
                return;
            }
            outcome = removeEgg.at(target);
        } else {
            Optional<EggPlacement> named = arguments.resolve(egg);
            if (named.isEmpty()) {
                messages.send(sender.bukkit(), Keys.ADMIN_NOT_FOUND);
                return;
            }
            outcome = removeEgg.byId(named.get().id());
        }

        switch (outcome) {
            case RemoveEgg.Outcome.Removed removed ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_REMOVED,
                        Text.placeholder("id", removed.placement().id().shortForm()));
            case RemoveEgg.Outcome.NotFound ignored -> messages.send(sender.bukkit(), Keys.ADMIN_NOT_FOUND);
        }
    }

    @FromConfig(value = "list", fallbackName = "list", description = "Print every egg, with its type and its position")
    @Permission(Permissions.ADMIN_LIST)
    public void list(Sender sender) {
        List<EggPlacement> all = placements.all();
        if (all.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ADMIN_LIST_EMPTY);
            return;
        }
        messages.send(sender.bukkit(), Keys.ADMIN_LIST_HEADER, Text.placeholder("count", String.valueOf(all.size())));
        for (EggPlacement placement : all) {
            messages.send(
                    sender.bukkit(),
                    Keys.ADMIN_LIST_ENTRY,
                    Text.placeholder("id", placement.id().shortForm()),
                    Text.parsed("type", editor.typeName(sender.bukkit(), placement.type())),
                    Text.placeholder("world", placement.position().world()),
                    Text.placeholder("x", String.valueOf(placement.position().x())),
                    Text.placeholder("y", String.valueOf(placement.position().y())),
                    Text.placeholder("z", String.valueOf(placement.position().z())));
        }
    }

    @FromConfig(
            value = "editor",
            fallbackName = "editor",
            description = "Open the editor, where a click teleports and a shift click removes")
    @Permission(Permissions.ADMIN_EDITOR)
    @PlayerOnly
    public void editor(Sender sender) {
        editor.open(player(sender));
    }

    @FromConfig(value = "tp", fallbackName = "tp", description = "Stand at an egg")
    @Permission(Permissions.ADMIN_TP)
    @PlayerOnly
    @SuppressWarnings("FutureReturnValueIgnored")
    public void teleport(Sender sender, @Arg("egg") @SuggestUsing(EggIdSuggestions.KEY) String egg) {
        Player admin = player(sender);
        Optional<EggPlacement> named = arguments.resolve(egg);
        if (named.isEmpty()) {
            messages.send(admin, Keys.ADMIN_NOT_FOUND);
            return;
        }

        EggPosition position = named.get().position();
        @Nullable World world = admin.getServer().getWorld(position.world());
        if (world == null) {
            messages.send(admin, Keys.ADMIN_WORLD_MISSING, Text.placeholder("world", position.world()));
            return;
        }
        admin.teleportAsync(new Location(world, position.centreX(), position.y() + 1.0d, position.centreZ()));
        messages.send(
                admin,
                Keys.ADMIN_TELEPORTED,
                Text.placeholder("id", named.get().id().shortForm()));
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Read the configuration and the content again")
    @Permission(Permissions.ADMIN_RELOAD)
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            reload.run();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Read the version this server runs")
    @Permission(Permissions.ADMIN)
    public void version(Sender sender) {
        messages.send(sender.bukkit(), Keys.VERSION, Text.placeholder("version", version));
    }

    private void report(Sender sender, EggPosition target, PlaceEgg.Outcome outcome) {
        switch (outcome) {
            case PlaceEgg.Outcome.Placed placed ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_PLACED,
                        Text.parsed(
                                "type",
                                editor.typeName(
                                        sender.bukkit(), placed.placement().type())),
                        Text.placeholder("id", placed.placement().id().shortForm()),
                        Text.placeholder("x", String.valueOf(target.x())),
                        Text.placeholder("y", String.valueOf(target.y())),
                        Text.placeholder("z", String.valueOf(target.z())));
            case PlaceEgg.Outcome.Occupied occupied ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_OCCUPIED,
                        Text.placeholder("id", occupied.existing().id().shortForm()));
            case PlaceEgg.Outcome.UnknownType unknown ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_TYPE_UNKNOWN,
                        Text.placeholder("type", unknown.type().value()));
        }
    }

    private void report(Sender sender, EditEgg.Outcome outcome) {
        switch (outcome) {
            case EditEgg.Outcome.Updated updated ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_UPDATED,
                        Text.placeholder("id", updated.placement().id().shortForm()));
            case EditEgg.Outcome.Unknown ignored -> messages.send(sender.bukkit(), Keys.ADMIN_NOT_FOUND);
            case EditEgg.Outcome.UnknownType unknown ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_TYPE_UNKNOWN,
                        Text.placeholder("type", unknown.type().value()));
            case EditEgg.Outcome.Occupied occupied ->
                messages.send(
                        sender.bukkit(),
                        Keys.ADMIN_OCCUPIED,
                        Text.placeholder("id", occupied.existing().id().shortForm()));
        }
    }

    private void line(Sender sender, String piece, String value) {
        messages.send(
                sender.bukkit(),
                Keys.ADMIN_SHOW_LINE,
                Text.placeholder("piece", piece),
                Text.placeholder("setting", value));
    }

    private @Nullable EggPosition positionOf(Sender sender, String written) {
        @Nullable Player admin = sender.player().orElse(null);
        String wanted = written.strip();
        if (wanted.isBlank() || HERE.equalsIgnoreCase(wanted)) {
            if (admin == null) {
                messages.send(sender.bukkit(), Keys.ADMIN_POSITION_NEEDED);
                return null;
            }
            @Nullable EggPosition target = targetOf(admin);
            if (target == null) {
                messages.send(admin, Keys.ADMIN_LOOK_AT_BLOCK);
            }
            return target;
        }

        List<String> words = new ArrayList<>();
        StringTokenizer tokens = new StringTokenizer(wanted);
        while (tokens.hasMoreTokens()) {
            words.add(tokens.nextToken());
        }
        if (words.size() != 3 && words.size() != 4) {
            messages.send(sender.bukkit(), Keys.ADMIN_INVALID_POSITION, Text.placeholder("written", wanted));
            return null;
        }
        String world = words.size() == 4
                ? words.get(3)
                : (admin == null ? "" : admin.getWorld().getName());
        if (world.isBlank()) {
            messages.send(sender.bukkit(), Keys.ADMIN_WORLD_NEEDED);
            return null;
        }
        if (sender.bukkit().getServer().getWorld(world) == null) {
            messages.send(sender.bukkit(), Keys.ADMIN_WORLD_MISSING, Text.placeholder("world", world));
            return null;
        }
        try {
            return new EggPosition(
                    world,
                    Integer.parseInt(words.get(0)),
                    Integer.parseInt(words.get(1)),
                    Integer.parseInt(words.get(2)));
        } catch (NumberFormatException notNumbers) {
            messages.send(sender.bukkit(), Keys.ADMIN_INVALID_POSITION, Text.placeholder("written", wanted));
            return null;
        }
    }

    private static @Nullable EggPosition targetOf(Player admin) {
        @Nullable Block block = admin.getTargetBlockExact(REACH);
        if (block == null || block.getType().isAir()) {
            return null;
        }
        return new EggPosition(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    private static Player player(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }

    @FromConfig(
            value = "doctor",
            fallbackName = "doctor",
            description = "Say how this plugin is, in one line per thing that can be wrong")
    @Permission(Permissions.ADMIN_DOCTOR)
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.placeholder("check", entry.name()),
                    Text.placeholder("said", entry.result().message()));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
