CREATE TABLE questions (
    text TEXT NOT NULL,
    answer1 TEXT NOT NULL,
    answer2 TEXT NOT NULL,
    answer3 TEXT NOT NULL,
    answer4 TEXT NOT NULL,
    right_answer INTEGER NOT NULL,
    level INTEGER NOT NULL
);

CREATE TABLE scores (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_name TEXT NOT NULL,
    prize INTEGER NOT NULL,
    level_reached INTEGER NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
);