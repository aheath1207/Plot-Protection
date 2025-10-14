CREATE TABLE IF NOT EXISTS players (
    uuid TEXT PRIMARY KEY,
    username TEXT
);

CREATE TABLE IF NOT EXISTS plots (
    plot_id INTEGER PRIMARY KEY AUTOINCREMENT,
    world_name TEXT NOT NULL,
    x_start INTEGER NOT NULL,
    z_start INTEGER NOT NULL,
    x_end INTEGER NOT NULL,
    z_end INTEGER NOT NULL,
    owner_uuid TEXT NOT NULL,
    FOREIGN KEY (owner_uuid) REFERENCES players(uuid)
);

CREATE TABLE IF NOT EXISTS plot_subusers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    plot_id INTEGER NOT NULL,
    player_uuid TEXT NOT NULL,
    FOREIGN KEY (plot_id) REFERENCES plots(plot_id),
    FOREIGN KEY (player_uuid) REFERENCES players(uuid)
);

CREATE TABLE IF NOT EXISTS permissions (
    permission_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT UNIQUE NOT NULL,
    description TEXT
);

CREATE TABLE IF NOT EXISTS plot_subuser_permissions (
    plot_subuser_id INTEGER NOT NULL,
    permission_id INTEGER NOT NULL,
    PRIMARY KEY (plot_subuser_id, permission_id),
    FOREIGN KEY (plot_subuser_id) REFERENCES plot_subusers(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(permission_id)
);
