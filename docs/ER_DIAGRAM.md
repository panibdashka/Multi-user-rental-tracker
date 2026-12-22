# SQLite schema

## users
| Column     | Data type | Constraints        | 
|------------|-----------|--------------------|
| id         | INTEGER   | PRIMARY KEY        |   
| username   | TEXT      | UNIQUE, NOT NULL, CHECK (length(trim(username)) > 0) |
| password   | TEXT      | NOT NULL, CHECK (length(password) > 0); bcrypt hash, never plaintext |
| created_at | TEXT      | NOT NULL, DEFAULT (CURRENT_TIMESTAMP)

## listed_items
| Column       | Data type | Constraints |
|--------------|-----------|-------------|
| item_id      | INTEGER   | PRIMARY KEY |
| owner_id     | INTEGER   | FOREIGN KEY REFERENCES users (id), NOT NULL |
| item_name    | TEXT      | NOT NULL, CHECK (length(trim(item_name)) > 0) |
| description  | TEXT      | -           |
| cost_per_day | INTEGER   | CHECK (typeof(cost_per_day) = 'integer' AND cost_per_day > 0), NOT NULL |
| status       | TEXT      | CHECK (status IN ('available', 'rented', 'unlisted')), NOT NULL     |
| created_at   | TEXT      | NOT NULL, DEFAULT (CURRENT_TIMESTAMP) |

## rentals
| Column      | Data type | Constraints |
|-------------|-----------|-------------|
| rental_id   | INTEGER   | PRIMARY KEY |
| item_id     | INTEGER   | FOREIGN KEY REFERENCES listed_items (item_id), NOT NULL |
| renter_id   | INTEGER   | FOREIGN KEY REFERENCES users (id), NOT NULL |
| start_time  | TEXT      | NOT NULL, DEFAULT(CURRENT_TIMESTAMP) |
| end_time    | TEXT      | NOT NULL, CHECK (end_time > start_time) |
| returned_at | TEXT      | NULL; CHECK (returned_at IS NULL OR returned_at >= start_time) |
| status      | TEXT      | NOT NULL, CHECK (status IN ('active', 'closed')); CHECK ((status = 'active') = (returned_at IS NULL)) |

Index `one_active_rental`: UNIQUE on `rentals(item_id) WHERE status = 'active'`.

## relationships
users -> listed_items (1:N): a user owns many items (`listed_items.owner_id`)
users -> rentals (1:N): a user rents many items (`rentals.renter_id`)
listed_items -> rentals (1:N): an item has a rental history, at most one active rental

```mermaid
erDiagram
    users {
        INTEGER id PK
        TEXT username UK "NOT NULL, not blank"
        TEXT password "NOT NULL, bcrypt hash"
        TEXT created_at "NOT NULL, DEFAULT CURRENT_TIMESTAMP"
    }

    listed_items {
        INTEGER item_id PK
        INTEGER owner_id FK "NOT NULL"
        TEXT item_name "NOT NULL"
        TEXT description "NULL"
        INTEGER cost_per_day "NOT NULL, integer > 0"
        TEXT status "NOT NULL, CHECK available, rented, unlisted"
        TEXT created_at "NOT NULL, DEFAULT CURRENT_TIMESTAMP"
    }

    rentals {
        INTEGER rental_id PK
        INTEGER item_id FK "NOT NULL"
        INTEGER renter_id FK "NOT NULL"
        TEXT start_time "NOT NULL, DEFAULT CURRENT_TIMESTAMP"
        TEXT end_time "NOT NULL, CHECK end_time > start_time"
        TEXT returned_at "NULL"
        TEXT status "NOT NULL, CHECK active, closed"
    }

    users ||--o{ listed_items : "owns (owner_id)"
    users ||--o{ rentals : "rents (renter_id)"
    listed_items ||--o{ rentals : "rented in (item_id)"
```

## Additional invariants

Every user can own items and rent other users' items; the service refuses a rental where renter_id equals the item's owner_id. Names cannot be empty after trimming. A price is stored as a positive SQLite integer in whole units. Each item has at most one active rental, enforced by a unique index on rentals(item_id) where status is active. The return timestamp is null exactly while active and cannot precede the start. All timestamps are UTC.
