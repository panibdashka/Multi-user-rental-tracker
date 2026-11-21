# Architecture notes (draft)

The assignment specifies five responsibility layers. The exact public interfaces must be agreed with the team before implementation.

```text
transport  ---> service  ---> repository  ---> infrastructure (SQLite/JDBC)
                  |               |
                  +---- domain ---+
```

- **Transport**: main loop, prompts, item/rental lists and pagination, view navigation. No SQL.
- **Service**: owner initialization, item state machine, rental rules, timing and atomic workflows. No SQL.
- **Repository**: CRUD, filtered reads and database error translation into typed exceptions. SQL only here.
- **Domain**: data structures (`User`, `Item`, `Rental`) and item/rental status definitions.
- **Infrastructure**: SQLite database file, connection lifecycle and per-connection foreign key enforcement.

## Critical discussion points

1. Specify the state transitions, including `rented -> unlisted` and preserving `unlisted` on return.
2. Decide how a single owner is identified, since `users` also contains renters.
3. Define a transaction boundary for creating renters, rental rows and item status changes.
4. Define repository methods and typed exception categories before work is divided.
5. Choose a clock/time representation and SQLite storage format.
6. Determine how to seed and commit a demo database without committing a developer's local data.

Do not treat this draft as a finished design or working application.
