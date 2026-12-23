# Demonstration

## Pipeline blocks a broken pull request

1. `git switch -c demo/broken-test`, change one expected value in any test (for example `"available"` to `"rented"` in `InventoryServiceTest.ownerCanDelistAndRelist`), commit and push.
2. Open a pull request into `main`. The checks list shows `tests` as failed and `docker-compose` as passed; the merge button stays disabled ("Required statuses must pass before merging").
3. Open the failed run from the PR: the Summary has the `jacoco-coverage-report` and `surefire-test-results` artifacts.
4. Revert the change and push again: `tests` turns green and the PR can merge. Close the PR without merging if it was only a demo.
5. `git push origin main` from a local commit is refused: main accepts changes only through pull requests.

## App from a fresh clone with Docker Compose

```sh
git clone <repo-url> rental-tracker && cd rental-tracker
docker compose run --rm app
```

The first run builds the image and copies the seeded database onto the `db` volume. Demo logins: meelis / meelis123, liisa / liisa123, siim / siim123.

1. **Register, log out, log back in.** Choose 2, register `mari` / `mari123`. Choose 5 to exit. Run `docker compose run --rm app` again, choose 1 and log in as `mari`.
2. **List, then rent from a second account.** As `mari` choose 1: `Bike`, `Helmet included`, `7`. Exit. Start again, log in as `liisa`, choose 3: the bike is listed with owner `mari`, and Liisa's own tent and ladder are not. Open the bike, choose 1 (Rent), enter `3`.
3. **Rejected input.** Still as `liisa`, choose 1 and enter `Lamp`, empty description, `-5`. The screen shows *Cost per day can't be negative.* Exit and read the log from its volume:
   ```sh
   docker compose run --rm -T app tail /data/logs/app.log
   ```
   It holds `WARN | validation.failed | op=item.list entity=Item field=cost reason=negative`, and no password anywhere.
4. **Confirm the return as the owner.** Log in as `mari`, choose 4, open the rental, choose 1.
5. **Data survives a restart.** `docker compose down`, then rebuild the image with `docker compose build --no-cache`. `docker compose run --rm app`, log in as `mari`: the bike and its history are still there. `docker volume ls` lists the `db` and `logs` volumes (prefixed with the project folder name). Only `docker compose down -v` deletes them.
6. **Tests.** `mvn clean verify` and open `target/site/jacoco/index.html`, or download the `jacoco-coverage-report` artifact from any CI run.

## Without Docker

Work on a copy so the tracked sample stays unchanged:

```sh
cp data/sample.db data/demo.db
mvn -q compile exec:java -Dexec.args=data/demo.db
```

The same steps apply; the log is `data/app.log`. `RENTAL_DB_PATH` and `RENTAL_LOG_PATH` work here too.

## Rebuilding the sample database

```sh
rm data/sample.db
sqlite3 data/sample.db < src/main/resources/schema.sql
sqlite3 data/sample.db < data/sample-data.sql
```
