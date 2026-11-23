<!-- OWNER: Team Lead (Domain / Service) | GITLAB ISSUE: Initialize project structure and define layer contracts (existing GitLab Issue #2) | STATUS: TODO SKELETON -->

# Proposed cross-layer contracts — TO CONFIRM IN TEAM CALL

The interfaces in `repository/` and public methods in `service/` are only **draft signatures**. They are **not approved implementation contracts** yet.

## Decisions to settle before feature PRs

1. How to distinguish the single owner from renters in `users` across restarts (the specification does not show an owner role column).
2. How item status `unlisted` coexists with an active rental, including return and relist rules.
3. SQL price representation vs `BigDecimal` in Java and input validation.
4. Timestamp precision, storage format and zone/clock policy.
5. How Repository methods obtain the *same* JDBC connection inside a service transaction.
6. Typed errors: database open, constraints by exact kind, not-found and bad row mapping.
7. Pagination convention (0-based page indices, five items/page) and stable sorting.
8. Ownership checks when inventory/rental identifiers are supplied.
9. Cross-layer DTO/model fields, constructor choices, and mapping rules.

## Dependency direction

Transport → Service → Repository interfaces → Infrastructure implementations → SQLite. Domain models are shared values, not a runtime intermediate layer. SQL belongs only in Repository/Infrastructure.

## Acceptance reminder

Do not close Issue #2 based on Maven setup alone: the contract agreements must be recorded and reviewed.
