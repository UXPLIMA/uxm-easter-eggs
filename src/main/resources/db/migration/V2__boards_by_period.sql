-- A board for every period: all time, this month, this week and today.
--
-- A row is one player's standing on one board in one window. A window is named by the moment it
-- started, in epoch milliseconds, and all time is the window that starts at zero. reached_at is
-- when the score last moved: of two equal scores, the one reached first ranks first.
CREATE TABLE IF NOT EXISTS {prefix}board (
    board_name   VARCHAR(16) NOT NULL,
    board_period VARCHAR(16) NOT NULL,
    window_start BIGINT      NOT NULL,
    player_id    VARCHAR(36) NOT NULL,
    score        BIGINT      NOT NULL,
    reached_at   BIGINT      NOT NULL,
    PRIMARY KEY (board_name, board_period, window_start, player_id)
);

-- The board sorts one window by score, and counts a window by score for the places.
CREATE INDEX {prefix}board_rank ON {prefix}board (board_name, board_period, window_start, score);

-- A player loads their own standings when they join.
CREATE INDEX {prefix}board_player ON {prefix}board (player_id);

-- The name a player was last let in under, so a board names a player who is away.
CREATE TABLE IF NOT EXISTS {prefix}name (
    player_id VARCHAR(36) NOT NULL,
    name      VARCHAR(32) NOT NULL,
    PRIMARY KEY (player_id)
);

-- The finds kept before periods existed are the all time board. A row of the discovery table is one
-- egg a player found, and the newest find of it is the moment the count last moved.
INSERT INTO {prefix}board (board_name, board_period, window_start, player_id, score, reached_at)
    SELECT 'found', 'alltime', 0, player_id, COUNT(*), MAX(found_at_ms) FROM {prefix}discovery GROUP BY player_id;
