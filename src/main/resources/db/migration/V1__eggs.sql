-- One row per placed egg. The block is unique, so two eggs can never share it: the in-memory map
-- refuses the second placement, and this index is the backstop for a second server writing at the
-- same moment into a shared database.
CREATE TABLE IF NOT EXISTS {prefix}placement (
    egg_id   VARCHAR(36) NOT NULL,
    egg_type VARCHAR(32) NOT NULL,
    world    VARCHAR(64) NOT NULL,
    x        INTEGER     NOT NULL,
    y        INTEGER     NOT NULL,
    z        INTEGER     NOT NULL,
    PRIMARY KEY (egg_id)
);

CREATE UNIQUE INDEX {prefix}placement_block ON {prefix}placement (world, x, y, z);

-- One row per player per egg, holding the most recent find. A repeatable type overwrites its own
-- row rather than adding a second one, so the row count is the number of distinct eggs found.
CREATE TABLE IF NOT EXISTS {prefix}discovery (
    player_id   VARCHAR(36) NOT NULL,
    egg_id      VARCHAR(36) NOT NULL,
    found_at_ms BIGINT      NOT NULL,
    PRIMARY KEY (player_id, egg_id)
);

-- Removing a placement deletes every discovery of it, and the leaderboard groups by player.
CREATE INDEX {prefix}discovery_egg ON {prefix}discovery (egg_id);
