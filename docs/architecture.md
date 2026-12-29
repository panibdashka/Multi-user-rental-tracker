# Rental Tracker architecture

The entry point opens `app.log` and one JDBC connection per session, injects the same connection into all SQLite adapters, runs the login screen and then the menu. It closes the connection on exit, on end of input and when startup fails.

| Layer | Responsibility |
|---|---|
| Domain | Immutable users, items, rentals, legal status transitions, one validator per entity |
| Service | Registration and login, ownership checks, inventory, rentals, transaction boundaries, the `PasswordHasher` contract |
| Repository | Persistence interfaces, transaction contract and exception categories |
| Infrastructure | SQLite schema, JDBC mapping, prepared statements, atomic writes, bcrypt hashing |
| Transport | Login screen, menu loop, pagination, detail views, deciding what the user sees versus what is logged |
| Logging | `StructuredLogger`, shared by every layer |

Outside the app: the `Dockerfile` builds the jar in a Maven stage and runs it on a JRE. `compose.yaml` defines the `app` service with the `db` and `logs` named volumes and the `RENTAL_DB_PATH` / `RENTAL_LOG_PATH` environment. `.github/workflows/ci.yml` builds and tests every push; `main` requires it to pass.

[Contracts](API_CONTRACTS.md) · [Database](ER_DIAGRAM.md) · [Demonstration](DEMO_GUIDE.md)
