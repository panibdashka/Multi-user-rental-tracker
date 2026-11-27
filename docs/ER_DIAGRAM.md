<!-- OWNER: Database developer (SQLite / Repository) | GITLAB ISSUE: Design SQLite schema and ER diagram | STATUS: TODO SKELETON -->

# ER diagram — TODO

Create an ERD for `users`, `listed_items`, `rentals` showing **all columns, types, constraints, and relationships**.

Check the schema against `src/main/resources/schema.sql`. Include primary/foreign keys, constraints, and the decision used to identify the initial owner.

## users
| Column     | Data type | Constraints        | 
|------------|-----------|--------------------|
| id         | INTEGER   | PRIMARY KEY        |   
| username   | TEXT      | UNIQUE, NOT NULL   |   
| password   | TEXT      | NULL               |   
| created_at | TEXT      | NOT NULL, DEFAULT(CURRENT_TIMESTAMP)

## listed_items
| Column       | Data type | Constraints |
|--------------|-----------|-------------|
| item_id      | INTEGER   | PRIMARY KEY |
| owner_id     | INTEGER   | FOREIGN KEY REFERENCES users (id), NOT NULL |
| item_name    | TEXT      | NOT NULL    |
| description  | TEXT      | -           |
| cost_per_day | INTEGER   | CHECK (cost_per_day > 0), NOT NULL      |
| status       | TEXT      | CHECK (status IN ('available', 'rented', 'unlisted')), NOT NULL     |
| created_at   | TEXT      | NOT NULL, DEFAULT(CURRENT_TIMESTAMP)

