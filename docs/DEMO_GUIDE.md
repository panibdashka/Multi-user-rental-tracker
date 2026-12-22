# Demonstration

## With Docker

```sh
docker build -t rental-tracker .
docker run -it -v rental-demo:/data rental-tracker
```

The first run copies the seeded database onto the volume. Demo logins: meelis / meelis123, liisa / liisa123, siim / siim123.

1. **Register, log out, log back in.** Choose 2, register `mari` / `mari123`. Choose 5 to exit. Run the same `docker run` again, choose 1 and log in as `mari`.
2. **List, then rent from a second account.** As `mari` choose 1: `Bike`, `Helmet included`, `7`. Exit. Start again, log in as `liisa`, choose 3: the bike is listed with owner `mari`, and Liisa's own tent and ladder are not. Open the bike, choose 1 (Rent), enter `3`.
3. **Rejected input.** Still as `liisa`, choose 1 and enter `Lamp`, empty description, `-5`. The screen shows *Cost per day can't be negative.* Choose 3, open an item, Rent, enter `0`: *Rental duration must be at least 1 day.* Exit and read the log:
   ```sh
   docker run --rm -v rental-demo:/data busybox tail /data/app.log
   ```
   It holds `WARN | validation.failed | op=item.list entity=Item field=cost reason=negative`, and no password anywhere.
4. **Confirm the return as the owner.** Log in as `mari`, choose 4, open the rental, choose 1. Choose 2, open the bike, `h` shows the closed rental.
5. **Data survives a restart.** `docker ps -a` shows the stopped container; remove it and rebuild the image if you like (`docker build -t rental-tracker .`). `docker run -it -v rental-demo:/data rental-tracker` still has `mari`, the bike and its history.
6. **Tests.** `mvn clean verify`, then open `target/site/jacoco/index.html`.

## Without Docker

Work on a copy so the tracked sample stays unchanged:

```sh
cp data/sample.db data/demo.db
mvn -q compile exec:java -Dexec.args=data/demo.db
```

The same steps apply; the log is `data/app.log`.

## Rebuilding the sample database

```sh
rm data/sample.db
sqlite3 data/sample.db < src/main/resources/schema.sql
sqlite3 data/sample.db < data/sample-data.sql
```
