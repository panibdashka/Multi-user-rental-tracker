package dev.rentaltracker.transport;

import dev.rentaltracker.RentalTrackerApplication;
import dev.rentaltracker.infrastructure.SQLiteConnectionFactory;
import java.io.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Whole sessions through the real app, database and log file. Each session is one app launch. */
class CliFlowTest {
    @TempDir Path dir;

    String run(String... input) {
        var buffer = new ByteArrayOutputStream();
        RentalTrackerApplication.run(dir.resolve("test.db"),
                new BufferedReader(new StringReader(String.join("\n", input))), new PrintStream(buffer));
        return buffer.toString();
    }

    String log() throws IOException { return Files.readString(dir.resolve("app.log")); }

    String scalar(String sql) throws Exception {
        try (var db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + dir.resolve("test.db"));
             var s = db.createStatement(); var rows = s.executeQuery(sql)) {
            return rows.getString(1);
        }
    }

    @Test void registerLogOutAndLogBackIn() throws Exception {
        String first = run("9", "2", "meelis", "hunter2", "5");
        assertTrue(first.contains("Invalid option. Enter 1 or 2."));
        assertTrue(first.contains("Account created. Welcome, meelis!"));
        assertTrue(first.contains("Goodbye!"));
        String second = run("1", "meelis", "wrong", "1", "nobody", "hunter2", "1", "meelis", "hunter2", "5");
        assertEquals(2, second.split("Wrong username or password.", -1).length - 1);
        assertTrue(second.contains("Welcome back, meelis!"));
        String register = run("2", "meelis", "x", "2", " ", "x", "2", "liisa", "", "2", "liisa", "pw", "5");
        assertTrue(register.contains("That username is already taken."));
        assertTrue(register.contains("Username is required."));
        assertTrue(register.contains("Password is required."));
        assertEquals("2", scalar("SELECT count(*) FROM users"));
        String log = log();
        assertTrue(log.contains("| user.logout       | user_id=1"));
        assertTrue(log.contains("| access.denied     | op=user.login reason=wrong_password user_id=1"));
        assertTrue(log.contains("reason=unknown_user"));
        assertTrue(log.contains("| validation.failed | op=user.register entity=User field=username reason=taken"));
    }

    @Test void listBrowseRentAndReturnAcrossTwoAccounts() throws Exception {
        run("2", "meelis", "pw1", "1", "Drill", "Two batteries", "4", "1", "Saw", "", "5", "5");
        String renter = run("2", "liisa", "pw2", "3", "1", "1", "0", "3", "1", "1", "abc",
                "3", "1", "1", "3", "3", "1", "b", "b", "5");
        assertTrue(renter.contains("=== Listings ==="));
        assertTrue(renter.contains("1) Drill | 4/day | meelis"));
        assertTrue(renter.contains("Owner: meelis"));
        assertTrue(renter.contains("Rental duration must be at least 1 day."));
        assertTrue(renter.contains("Rental duration must be a whole number of days."));
        assertTrue(renter.contains("Rented Drill."));
        String lastList = renter.substring(renter.lastIndexOf("=== Listings ==="));
        assertFalse(lastList.contains("Drill"));
        assertTrue(lastList.contains("Saw"));
        assertEquals("2", scalar("SELECT renter_id FROM rentals"));
        assertEquals("rented", scalar("SELECT status FROM listed_items WHERE item_name='Drill'"));

        String ownerSession = run("1", "meelis", "pw1", "3", "4", "1", "1", "2", "1", "h", "b", "b", "b", "5");
        assertTrue(ownerSession.contains("Drill | liisa | due UTC"));
        assertTrue(ownerSession.contains("Return confirmed."));
        assertTrue(ownerSession.contains("Rental #1"));
        assertEquals("available", scalar("SELECT status FROM listed_items WHERE item_name='Drill'"));
        String log = log();
        assertTrue(log.contains("| item.listed       | item_id=1 owner_id=1"));
        assertTrue(log.contains("| rental.created    | rental_id=1 item_id=1 renter_id=2"));
        assertTrue(log.contains("| return.confirmed  | rental_id=1 item_id=1 owner_id=1"));
        assertTrue(log.contains("op=listings.browse entity=Rental field=duration reason=zero"));
    }

    @Test void ownListingsAreNotOffered() {
        String output = run("2", "meelis", "pw", "1", "Drill", "", "4", "3", "5");
        assertTrue(output.substring(output.indexOf("=== Listings ===")).contains("Nothing to show here yet."));
    }

    @Test void rejectedListingShowsMessageAndLogsDetail() throws Exception {
        String output = run("2", "meelis", "pw", "1", "Drill", "", "-5", "1", " ", "", "4", "1", "Drill", "", "ten",
                "2", "b", "5");
        assertTrue(output.contains("Cost per day can't be negative."));
        assertTrue(output.contains("Item name is required."));
        assertTrue(output.contains("Cost per day must be a number."));
        assertTrue(output.contains("Nothing to show here yet."));
        assertEquals("0", scalar("SELECT count(*) FROM listed_items"));
        assertTrue(log().contains("| WARN  | validation.failed | op=item.list entity=Item field=cost reason=negative"));
    }

    @Test void delistRelistAndBlockedRelist() {
        run("2", "meelis", "pw", "1", "Tent", "", "6", "5");
        run("2", "liisa", "pw", "3", "1", "1", "2", "5");
        String output = run("1", "meelis", "pw", "2", "1", "1", "2", "1", "1", "4", "1", "1", "2", "1", "1", "5");
        assertTrue(output.contains("Delisted Tent"));
        assertTrue(output.contains("Cannot relist an item that is still out on rental."));
        assertTrue(output.contains("Return confirmed."));
        assertTrue(output.contains("Relisted Tent"));
    }

    @Test void backAndInvalidChoicesInEveryDetailView() {
        run("2", "meelis", "pw", "1", "Tent", "", "6", "5");
        run("2", "liisa", "pw", "3", "1", "x", "b", "3", "1", "1", "2", "b", "5");
        // inventory detail: invalid, back; history: open the rental; return view: back
        String output = run("1", "meelis", "pw", "2", "1", "?", "b", "1", "h", "1", "b", "b", "b", "4", "1", "b", "b", "5");
        assertTrue(output.contains("Invalid choice."));
        assertTrue(output.contains("=== Rental history ==="));
        assertTrue(output.contains("returned UTC pending"));
        assertTrue(output.contains("=== Active rentals ==="));
    }

    @Test void unwritableLogFileStopsStartup() throws Exception {
        Files.createDirectory(dir.resolve("app.log"));
        assertTrue(run("2").contains("Cannot access database file."));
    }

    @Test void passwordNeverReachesTheLog() throws Exception {
        run("2", "meelis", "Pa55-secret", "5");
        run("1", "meelis", "Pa55-wrong", "1", "meelis", "Pa55-secret", "5");
        String hash = scalar("SELECT password FROM users");
        String log = log();
        assertFalse(log.contains("Pa55"));
        assertFalse(log.contains(hash));
        assertFalse(log.contains("$2b$"));
    }

    @Test void endOfInput() throws Exception {
        assertTrue(run("2", "meelis").contains("Input closed."));
        assertTrue(log().contains("| input.closed"));
        assertTrue(log().contains("| db.closed"));
    }

    @Test void databaseErrorReturnsToMenu() throws Exception {
        run("2", "meelis", "pw", "5");
        try (var db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + dir.resolve("test.db"));
             var s = db.createStatement()) {
            s.execute("CREATE TRIGGER stop BEFORE INSERT ON listed_items BEGIN SELECT RAISE(ABORT,'private'); END");
        }
        String result = run("1", "meelis", "pw", "1", "Bike", "", "10", "2", "5");
        assertTrue(result.contains("The database is unavailable right now"));
        assertFalse(result.contains("private"));
        assertTrue(result.contains("My inventory"));
        assertTrue(log().contains("| ERROR | db.query          | op=item.list error=database_error"));
        assertTrue(log().contains("private"));
    }

    @Test void startupFailureIsLoggedAndExits() throws Exception {
        Files.createDirectory(dir.resolve("test.db"));
        String output = run("2");
        assertTrue(output.contains("Database unavailable. The app cannot start"));
        assertFalse(output.contains("Do you have an account?"));
        assertTrue(log().contains("| ERROR | db.open"));
        assertFalse(log().contains("db.opened"));
    }

    @Test void brokenSchemaClosesConnectionAndExits() throws Exception {
        Files.writeString(dir.resolve("test.db"), "this is not a SQLite database, just some text to fill a page");
        assertTrue(run("2").contains("The app cannot start"));
        assertTrue(log().contains("exception=RepositoryException"));
        Files.delete(dir.resolve("test.db")); // fails on a still-open handle on some systems
    }
}
