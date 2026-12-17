# Demonstration

From the project root with JDK 17 and Maven 3.9, choose an unused filename for the first run. Keep the same path for the restart.

```sh
mvn -q compile exec:java -Dexec.args=data/walkthrough.db
```

1. Enter Mira as owner. Choose 1, then Camera, Lens included, 35.
2. Choose 2, 1, 1 to delist. Repeat 2, 1, 1 to relist.
3. Choose 3, 1, 1, then enter Max and 2. Check the due time.
4. Choose 4, 1, 1 to confirm return. Exit with 5.
5. Repeat the launch command. The owner loads automatically. Choose 2, 1, h, 1 to check the closed rental. Enter b, b, 5.
6. For the delisted return case, rent again, delist while rented, try relisting, then return. Verify that the item stays unlisted until relisted.
7. Run mvn clean verify and open target/site/jacoco/index.html.

## Six-item dataset

Use a disposable copy to preserve the checked-in sample. On macOS or Linux run

```sh
db=$(mktemp)
cp data/sample.db "$db"
mvn -q compile exec:java -Dexec.args="$db"
```

Choose 2, n, 6 for the kayak. Use b, p, b, 5 to go back and exit. To rebuild an empty sample file, apply src/main/resources/schema.sql and then data/sample-data.sql to a new SQLite database.
