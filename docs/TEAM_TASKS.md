<!-- OWNER: Team Lead (Domain / Service) | GITLAB ISSUE: Initialize project structure and define layer contracts (existing GitLab Issue #2) | STATUS: TODO SKELETON -->

# Rental Tracker — work ownership and file map

**This is a TODO scaffold, not a working Rental Tracker application.**

GitLab Issues are identified by **exact titles** below. Only the original project-foundation task has a verified issue number (#2). Do not assume CSV import preserves our planning numbers.

## Team Lead — Domain & Service

- **Initialize project structure and define layer contracts** (`#2`): `docs/API_CONTRACTS.md`, cross-team decisions and project foundation.
- **Implement domain models and item state machine**: `domain/User.java`, `Item.java`, `Rental.java`, `ItemStatus.java`, `RentalStatus.java`, `ItemAction.java`, `ItemStateMachine.java`.
- **Implement account and inventory services**: `service/AccountService.java`, `InventoryService.java`.
- **Implement rental and return services**: `service/RentalService.java`; coordinate transaction API.
- **Add business logic and state transition tests**: `src/test/.../domain/ItemStateMachineTest.java`, `src/test/.../service/*Test.java`.
- **Configure JaCoCo and verify coverage**: `docs/COVERAGE_CHECKLIST.md`; existing `pom.xml` already contains JaCoCo configuration.

## Database developer — SQLite & Repository

- **Design SQLite schema and ER diagram**: `src/main/resources/schema.sql`, `docs/ER_DIAGRAM.md`.
- **Implement database connection and exception handling**: `infrastructure/SQLiteConnectionFactory.java`, `DatabaseInitializer.java`, `SqliteExceptionTranslator.java`, `repository/exception/*.java`.
- **Implement User and Item repositories**: `repository/UserRepository.java`, `ItemRepository.java`, `infrastructure/sqlite/SqliteUserRepository.java`, `SqliteItemRepository.java`.
- **Implement Rental repository and transaction support**: `repository/RentalRepository.java`, `infrastructure/sqlite/SqliteRentalRepository.java`, `SqliteTransactionManager.java`.
- **Add repository and database constraint tests**: `src/test/.../infrastructure/*Test.java`.
- **Create seeded database with sample items**: `data/sample-data.sql`, then commit a real seeded SQLite database file.

## CLI developer — Transport

- **Implement application entry point and main menu**: existing `RentalTrackerApplication.java`, `transport/MainMenu.java`.
- **Implement reusable list pagination**: `transport/Pagination.java`.
- **Implement inventory and item management screens**: `transport/InventoryScreen.java`.
- **Implement rental and return screens**: `transport/RentalScreen.java`.
- **Add CLI input validation and tests**: `transport/ConsoleInput.java`, `UserFacingErrorPresenter.java`, `src/test/.../transport/*Test.java`.
- **Write README and demonstration guide**: `docs/DEMO_GUIDE.md`, update existing root `README.md` after behavior is working.

## Shared rules

1. Everyone agrees on `docs/API_CONTRACTS.md` before building dependent features. Proposed interfaces may change via review.
2. Work in feature branches, open small PRs, and link to corresponding **GitLab Issue title or URL** in the PR description.
3. One PR should be reviewed by someone other than its author. Use the GitLab board to track work even if code is on GitHub.
4. Never commit `target/`, IDE state, secrets, or a local production DB. The required sample DB and JaCoCo report are intentionally tracked in their agreed locations.
5. A TODO or an `UnsupportedOperationException` is **not** a completed feature. Placeholder test classes contain no active tests.
6. Don't duplicate `pom.xml`, root `README.md`, or `.gitignore` from this overlay — they already exist in the starter project.
