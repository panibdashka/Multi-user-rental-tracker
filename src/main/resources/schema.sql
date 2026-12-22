CREATE TABLE IF NOT EXISTS users(
    id INTEGER PRIMARY KEY,
    username TEXT UNIQUE NOT NULL CHECK (length(trim(username)) > 0),
    password TEXT NOT NULL CHECK (length(password) > 0), -- bcrypt hash, never plaintext
    created_at TEXT NOT NULL DEFAULT (CURRENT_TIMESTAMP)
);
CREATE TABLE IF NOT EXISTS listed_items (
    item_id INTEGER PRIMARY KEY,
    owner_id INTEGER NOT NULL REFERENCES users(id),
    item_name TEXT NOT NULL CHECK (length(trim(item_name)) > 0),
    description TEXT,
    cost_per_day INTEGER NOT NULL CHECK (typeof(cost_per_day) = 'integer' AND cost_per_day > 0),
    status TEXT NOT NULL CHECK (status IN ('available', 'rented', 'unlisted')),
    created_at TEXT NOT NULL DEFAULT (CURRENT_TIMESTAMP)
);
CREATE TABLE IF NOT EXISTS rentals (
    rental_id INTEGER PRIMARY KEY,
    item_id INTEGER NOT NULL REFERENCES listed_items(item_id),
    renter_id INTEGER NOT NULL REFERENCES users(id),
    start_time TEXT NOT NULL DEFAULT (CURRENT_TIMESTAMP),
    end_time TEXT NOT NULL CHECK (end_time > start_time),
    returned_at TEXT,
    status TEXT NOT NULL CHECK (status IN ('active', 'closed')),
    CHECK ((status = 'active') = (returned_at IS NULL)),
    CHECK (returned_at IS NULL OR returned_at >= start_time)
);
CREATE UNIQUE INDEX IF NOT EXISTS one_active_rental ON rentals(item_id) WHERE status='active';
