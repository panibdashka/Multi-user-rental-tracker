# Rental Tracker architecture

The application entry point owns one JDBC connection per CLI session and injects the same connection into all SQLite adapters. It closes the connection on exit and end of input.

| Layer | Responsibility |
|---|---|
| Domain | Immutable users, items, rentals, value validation and legal status transitions |
| Service | Owner initialization, inventory, authorization by owner ID, rental timing, transaction boundaries |
| Repository | Persistence interfaces, transaction contract and exception categories |
| Infrastructure | SQLite schema, JDBC mapping, prepared statements and atomic writes |
| Transport | Menu loop, input validation, error presentation, navigation and paged detail views |

[Contracts](API_CONTRACTS.md) · [Database](ER_DIAGRAM.md) · [Demonstration](DEMO_GUIDE.md)
