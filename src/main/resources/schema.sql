-- OWNER: Database developer (SQLite / Repository)
-- GITLAB ISSUE: Design SQLite schema and ER diagram
-- STATUS: TODO. There are NO SQL tables in this template yet.
-- Create: users, listed_items, rentals with keys, checks and defaults.
-- IMPORTANT: PRAGMA foreign_keys = ON must be enabled per connection.
-- Agree cost representation (e.g., integer minor units vs decimal) with Team Lead.

CREATE TABLE IF NOT EXISTS users(
    id INTEGER PRIMARY KEY,
    username TEXT UNIQUE NOT NULL,
    password TEXT NULL,
    created_at TEXT NOT NULL DEFAULT (CURRENT_TIMESTAMP)
);
CREATE TABLE IF NOT EXISTS listed_items (
    item_id INTEGER PRIMARY KEY,
    owner_id INTEGER NOT NULL REFERENCES users(id),
    item_name TEXT NOT NULL,
    description TEXT,
    cost_per_day INTEGER NOT NULL CHECK (cost_per_day > 0),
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
    status TEXT NOT NULL CHECK (status IN ('active', 'closed'))
);