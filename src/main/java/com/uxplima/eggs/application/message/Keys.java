package com.uxplima.eggs.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'EGGS'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'EGGS'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'EGGS'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'EGGS'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'EGGS'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER("language.set-player", "<tag:'EGGS'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'EGGS'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'EGGS'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'EGGS'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'EGGS'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    TOP_HEADER("top.header", "<tag:'EGGS'> <body><board><subtext>, <period>"),
    TOP_LINE("top.line", "<crumb><rank><subtext> <value><player><subtext> with <value><score>"),
    TOP_EMPTY("top.empty", "<tag:'EGGS'> <body>Nobody is on this board yet."),
    TOP_UNKNOWN("top.unknown", "<etag:'ERROR'> <body>There is no board <value><board> <period><body>."),
    BOARD_FOUND("board.found", "The most eggs found"),
    PERIOD_ALLTIME("period.alltime", "all time"),
    PERIOD_MONTHLY("period.monthly", "this month"),
    PERIOD_WEEKLY("period.weekly", "this week"),
    PERIOD_DAILY("period.daily", "today"),
    PLACEHOLDER_NOBODY("placeholder.nobody", "Nobody"),
    PLACEHOLDER_NONE("placeholder.none", "-"),
    PLACEHOLDER_RESETS_DAYS("placeholder.resets.days", "<days>d <hours>h"),
    PLACEHOLDER_RESETS_HOURS("placeholder.resets.hours", "<hours>h <minutes>m"),
    PLACEHOLDER_RESETS_MINUTES("placeholder.resets.minutes", "<minutes>m"),

    VERSION("admin.version", "<tag:'EGGS'> <body>uxmEasterEggs <value><version>"),
    RELOADED("admin.reloaded", "<tag:'EGGS'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),
    ADMIN_PLACED(
            "admin.placed",
            "<tag:'EGGS'> <body><value><type><body> is placed at <value><x> <y> <z><body>, as <value><id><body>."),
    ADMIN_TYPE_UNKNOWN("admin.type-unknown", "<etag:'ERROR'> <body>There is no egg type named <value><type><body>."),
    ADMIN_OCCUPIED("admin.occupied", "<etag:'ERROR'> <body>An egg already sits on that block, <value><id><body>."),
    ADMIN_REMOVED("admin.removed", "<tag:'EGGS'> <body>The egg <value><id><body> is removed."),
    ADMIN_PLAYER_RESET(
            "admin.player-reset",
            "<tag:'EGGS'> <body><value><player><body> has found no egg now, and is off every board."),
    ADMIN_PLAYER_UNKNOWN(
            "admin.player-unknown", "<etag:'ERROR'> <body>Nobody called <value><player><body> has been here."),
    ADMIN_NOT_FOUND("admin.not-found", "<etag:'ERROR'> <body>There is no egg with that id."),
    ADMIN_LIST_HEADER("admin.list-header", "<tag:'EGGS'> <body>There are <value><count><body> eggs:"),
    ADMIN_LIST_ENTRY("admin.list-entry", "<crumb><id><subtext> <value><type><subtext> in <value><world> <x> <y> <z>"),
    ADMIN_LIST_EMPTY("admin.list-empty", "<tag:'EGGS'> <body>There is no egg on the map yet."),
    ADMIN_TELEPORTED("admin.teleported", "<tag:'EGGS'> <body>You are at the egg <value><id><body>."),
    ADMIN_WORLD_MISSING("admin.world-missing", "<etag:'ERROR'> <body>The world <value><world><body> is not loaded."),
    ADMIN_LOOK_AT_BLOCK("admin.look-at-block", "<etag:'ERROR'> <body>Look at the block that should hold the egg."),
    ADMIN_UPDATED("admin.updated", "<tag:'EGGS'> <body>The egg <value><id><body> is saved."),
    ADMIN_SHOW_HEADER("admin.show.header", "<tag:'EGGS'> <body><value><id>"),
    ADMIN_SHOW_LINE("admin.show.line", "<subtext>  <piece> <body><value><setting>"),
    ADMIN_NO_SUCH_PIECE(
            "admin.no-such-piece",
            "<etag:'ERROR'> <body>An egg has no piece called <value><piece><body>. The pieces are:"
                    + " <value>type, position<body>."),
    ADMIN_TYPE_NEEDED(
            "admin.type-needed",
            "<etag:'ERROR'> <body>The console cannot open the picker. Name the type:"
                    + " <value>create <type> <x> <y> <z> <world>"),
    ADMIN_EGG_NEEDED(
            "admin.egg-needed", "<etag:'ERROR'> <body>The console looks at nothing. Name the egg: <value>delete <egg>"),
    ADMIN_POSITION_NEEDED(
            "admin.position-needed",
            "<etag:'ERROR'> <body>The console looks at nothing. Give the block:" + " <value><x> <y> <z> <world>"),
    ADMIN_WORLD_NEEDED(
            "admin.world-needed", "<etag:'ERROR'> <body>The console stands nowhere. Name the world after the block."),
    ADMIN_INVALID_POSITION(
            "admin.invalid-position",
            "<etag:'ERROR'> <body><value><written><body> is not three whole numbers, and it is not"
                    + " <value>here<body>."),

    EGG_ALREADY_FOUND("egg.already-found", "<tag:'EGGS'> <body>You have already found this egg."),
    EGG_COOLING("egg.cooling", "<tag:'EGGS'> <body>This egg is ready again in <value><time><body>."),
    EGG_UNKNOWN_TYPE("egg.unknown-type", "<etag:'ERROR'> <body>This egg has no type. Tell an operator."),
    EGG_FOUND("egg.found", "<tag:'EGGS'> <body>You found a <type><body>."),
    EGG_COUNT("egg.count", "<subtext><value><found><subtext> of <value><total>"),
    TYPE_COMMON_NAME("type.common.name", "<body>Common Egg"),
    TYPE_GOLDEN_NAME("type.golden.name", "<warn>Golden Egg"),
    TYPE_GOLDEN_HINT("type.golden.hint", "<subtext>Well hidden."),
    EGG_PROGRESS(
            "egg.progress", "<tag:'EGGS'> <body>You have found <value><found><body> of <value><total><body> eggs."),

    MILESTONE_REACHED("milestone.reached", "<tag:'EGGS'> <body>You reached <value><count><body> eggs."),
    MILESTONE_BROADCAST(
            "milestone.broadcast", "<tag:'EGGS'> <body><value><player><body> has found <value><count><body> eggs."),

    COMPLETION_REACHED("completion.reached", "<tag:'EGGS'> <body>You have found every egg on the map."),
    COMPLETION_BROADCAST(
            "completion.broadcast", "<tag:'EGGS'> <body><value><player><body> has found every egg on the map."),

    RADAR_ON("radar.on", "<tag:'EGGS'> <body>The radar is on."),
    RADAR_OFF("radar.off", "<tag:'EGGS'> <body>The radar is off."),
    RADAR_HINT("radar.hint", "<tag:'EGGS'> <body>An egg is about <value><distance><body> blocks away."),

    MENU_MISSING(
            "menu.missing", "<etag:'ERROR'> <body>This server has no <value><menu><body> window. Its file is gone."),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),

    MENU_COLLECTION_TITLE("menu.collection.title", "Egg collection"),
    MENU_COLLECTION_TILE_TITLE("menu.collection.tile.title", "<type>"),
    MENU_COLLECTION_CRUMB("menu.collection.tile.crumb", "Egg type"),
    MENU_COLLECTION_DESCRIPTION(
            "menu.collection.tile.description",
            "One kind of egg hidden on the map.\nEvery one of them is found on its own."),
    MENU_COLLECTION_ACTION("menu.collection.tile.action", "<type_action>"),
    MENU_COLLECTION_FOUND_LABEL("menu.collection.tile.found.label", "Found"),
    MENU_COLLECTION_FOUND_VALUE(
            "menu.collection.tile.found.value", "<value><type_found><subtext> of <value><type_total>"),
    MENU_COLLECTION_STATE_LABEL("menu.collection.tile.state.label", "State"),
    MENU_COLLECTION_STATE_VALUE("menu.collection.tile.state.value", "<type_state>"),
    MENU_COLLECTION_STATE_COMPLETE("menu.collection.state-complete", "<good>Complete"),
    MENU_COLLECTION_STATE_PARTIAL("menu.collection.state-partial", "<cta>Started"),
    MENU_COLLECTION_STATE_MISSING("menu.collection.state-missing", "<subtext>Not found yet"),
    MENU_COLLECTION_ACTION_COMPLETE("menu.collection.action-complete", "<subtext>You have found every one of these"),
    MENU_COLLECTION_ACTION_PARTIAL("menu.collection.action-partial", "<subtext>Keep looking for the rest"),
    MENU_COLLECTION_ACTION_MISSING("menu.collection.action-missing", "<subtext>You have not found one of these yet"),

    MENU_SUMMARY_TITLE("menu.summary.title", "Your progress"),
    MENU_SUMMARY_CRUMB("menu.summary.crumb", "Egg collection"),
    MENU_SUMMARY_DESCRIPTION(
            "menu.summary.description",
            "Every egg you have found on this map.\nThe count follows the eggs an operator places."),
    MENU_SUMMARY_FOUND_LABEL("menu.summary.found.label", "Found"),
    MENU_SUMMARY_FOUND_VALUE("menu.summary.found.value", "<value><found><subtext> of <value><total>"),
    MENU_SUMMARY_PERCENT_LABEL("menu.summary.percent.label", "Share"),
    MENU_SUMMARY_PERCENT_VALUE("menu.summary.percent.value", "<value><percent><subtext> per cent"),

    MENU_LEADERBOARD_TITLE("menu.leaderboard.title", "Top finders"),
    MENU_LEADERBOARD_TILE_TITLE("menu.leaderboard.tile.title", "<player>"),
    MENU_LEADERBOARD_CRUMB("menu.leaderboard.tile.crumb", "Rank <rank>"),
    MENU_LEADERBOARD_DESCRIPTION(
            "menu.leaderboard.tile.description",
            "One of the players who found the most eggs.\nThe order is the number found."),
    MENU_LEADERBOARD_FOUND_LABEL("menu.leaderboard.tile.found.label", "Found"),
    MENU_LEADERBOARD_FOUND_VALUE(
            "menu.leaderboard.tile.found.value", "<value><board_found><subtext> of <value><board_total>"),
    MENU_LEADERBOARD_EMPTY_TITLE("menu.leaderboard.empty.title", "Nobody yet"),
    MENU_LEADERBOARD_EMPTY_CRUMB("menu.leaderboard.empty.crumb", "Top finders"),
    MENU_LEADERBOARD_EMPTY_DESCRIPTION(
            "menu.leaderboard.empty.description",
            "No player has found an egg.\nThe first one to find one opens this list."),
    MENU_LEADERBOARD_EMPTY_ACTION("menu.leaderboard.empty.action", "<subtext>Go and look for one"),

    MENU_ADMIN_TITLE("menu.admin.title", "Placed eggs"),
    MENU_ADMIN_TILE_TITLE("menu.admin.tile.title", "<egg_type>"),
    MENU_ADMIN_CRUMB("menu.admin.tile.crumb", "Placed egg"),
    MENU_ADMIN_DESCRIPTION(
            "menu.admin.tile.description", "One egg standing on the map.\nAn egg is removed by its own id."),
    MENU_ADMIN_ACTION(
            "menu.admin.tile.action", "<cta>Click<subtext> to go there\n<cta>Shift click<subtext> to remove it"),
    MENU_ADMIN_ID_LABEL("menu.admin.tile.id.label", "Id"),
    MENU_ADMIN_ID_VALUE("menu.admin.tile.id.value", "<value><egg_id>"),
    MENU_ADMIN_PLACE_LABEL("menu.admin.tile.place.label", "Where"),
    MENU_ADMIN_PLACE_VALUE("menu.admin.tile.place.value", "<value><egg_world> <egg_x> <egg_y> <egg_z>"),
    MENU_ADMIN_EMPTY_TITLE("menu.admin.empty.title", "No egg yet"),
    MENU_ADMIN_EMPTY_CRUMB("menu.admin.empty.crumb", "Placed eggs"),
    MENU_ADMIN_EMPTY_DESCRIPTION(
            "menu.admin.empty.description", "No egg stands on the map.\nPlace one while you look at a block."),
    MENU_ADMIN_EMPTY_ACTION("menu.admin.empty.action", "<subtext>Place the first one"),

    MENU_PICKER_TITLE("menu.picker.title", "Choose an egg type"),
    MENU_PICKER_TILE_TITLE("menu.picker.tile.title", "<pick_type>"),
    MENU_PICKER_CRUMB("menu.picker.tile.crumb", "Egg type"),
    MENU_PICKER_DESCRIPTION(
            "menu.picker.tile.description",
            "One of the types in the types folder.\nThe block you look at holds the egg."),
    MENU_PICKER_ACTION("menu.picker.tile.action", "<cta>Click<subtext> to place one here"),
    MENU_PICKER_EMPTY_TITLE("menu.picker.empty.title", "No type yet"),
    MENU_PICKER_EMPTY_CRUMB("menu.picker.empty.crumb", "Egg types"),
    MENU_PICKER_EMPTY_DESCRIPTION(
            "menu.picker.empty.description", "The types folder is empty.\nCopy the shipped file to add a type."),
    MENU_PICKER_EMPTY_ACTION("menu.picker.empty.action", "<subtext>Add a file to the types folder"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'EGGS'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT("admin.doctor.storage.silent", "the storage did not answer, so found eggs are not saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");
    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
