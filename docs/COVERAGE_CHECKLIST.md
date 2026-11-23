<!-- OWNER: Team Lead (Domain / Service) | GITLAB ISSUE: Configure JaCoCo and verify coverage | STATUS: TODO SKELETON -->

# Coverage verification — TODO

The existing `pom.xml` already configures the JaCoCo agent and report goal.

- [ ] Run `mvn clean verify` against completed features.
- [ ] Inspect JaCoCo HTML and XML reports.
- [ ] Agree which coverage counters fulfill the specification's "100%" requirement.
- [ ] Add tests for missing paths; no fake tests that only call methods.
- [ ] Commit the required coverage report to an intentional tracked location (e.g. `docs/coverage/`).
- [ ] Verify clean clone setup and a real seeded SQLite database file.
