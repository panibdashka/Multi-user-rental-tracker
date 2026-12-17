# Verification

Run `mvn clean verify` on JDK 17. Inspect `target/site/jacoco/index.html` and compare XML counters to the [saved summary](coverage/README.md). The saved CSV lists every production class. No production filters are configured.

The suite uses JUnit 5, disposable SQLite files, constraint failures, intentional trigger aborts, scripted CLI interactions and repeated connections. Direct JDBC queries confirm final state. The demo guide covers a separate multi-process check.
