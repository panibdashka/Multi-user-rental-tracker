# JaCoCo verification

Maven 3.10.0 on OpenJDK 27 (compiled for Java 17) · JaCoCo 0.8.16 · JUnit 5

`mvn clean verify` completed with 137 tests, zero failures, zero errors and zero skipped. No production classes are excluded.

| Counter | Covered | Missed | Coverage |
|---|---:|---:|---:|
| Instruction | 3834 | 19 | 99.51% |
| Branch | 243 | 0 | 100.00% |
| Line | 641 | 4 | 99.38% |
| Complexity | 302 | 0 | 100.00% |
| Method | 174 | 0 | 100.00% |
| Class | 42 | 0 | 100.00% |

## What is not covered, and why

All four lines are in `RentalTrackerApplication` and run only when **closing** the SQLite connection throws:

- the `catch (SQLException e)` that logs `db.close` when the connection fails to close at exit;
- `closeAfterFailure`'s `catch (SQLException e)`, which keeps a close failure as a suppressed exception when schema setup has already failed.

With the real SQLite driver a close does not fail in practice, and the tests use the real driver, not mocks. Reaching these lines would need a fake `Connection`, which would test the fake rather than the app. They stay as cleanup safety nets.

[Class-level CSV](jacoco.csv) · Run `mvn clean verify` to regenerate the HTML report in `target/site/jacoco/index.html`.

Coverage shows which code the tests run. It does not prove correctness for every possible input or database version.
