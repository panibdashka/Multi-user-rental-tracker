# Verification

Run `mvn clean verify` on JDK 17 or newer. Inspect `target/site/jacoco/index.html` and compare XML counters to the [saved summary](coverage/README.md). The saved CSV lists every production class. No production filters are configured.

The suite uses JUnit 5, disposable SQLite files, constraint failures, intentional trigger aborts, scripted CLI interactions and repeated connections. Direct JDBC queries confirm final state. New surfaces have their own tests: `AccountServiceTest` (hashing, login), `ValidatorTest` (each validator, normal and rejected input), `InventoryServiceTest` and `RentalServiceTest` (ownership, renting your own item), `StructuredLoggerTest` and `FailureHandlingTest` (entry format, levels, fields) and `CliFlowTest` (whole sessions across two accounts, the log file, and that no password or hash ever reaches the log).
