package dev.rentaltracker.transport;

import dev.rentaltracker.RentalTrackerApplication;
import dev.rentaltracker.infrastructure.SQLiteConnectionFactory;
import java.io.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CliFlowTest {
    @TempDir Path dir;

    String run(String... input) {
        var buffer = new ByteArrayOutputStream();
        RentalTrackerApplication.run(dir.resolve("test.db"),
                new BufferedReader(new StringReader(String.join("\n", input))), new PrintStream(buffer));
        return buffer.toString();
    }

    @Test void menuToHistoryAndRestart() throws Exception {
        String result = run("", "Olena", "oops", "2", "1", "", "Camera", "Digital", "bad", "0", "35",
                "2", "1", "?", "b", "1", "1", "2", "1", "1",
                "3", "9", "1", "b", "1", "1", "Max", "0", "bad", "4",
                "2", "1", "1", "2", "1", "1", "4", "1", "b", "1", "1", "5");
        for (String message : new String[]{"Invalid choice", "Invalid daily price", "Listed Camera",
                "Delisted Camera", "Relisted Camera", "Rental recorded", "Cannot RELIST", "Return confirmed", "Goodbye"})
            assertTrue(result.contains(message), result);
        String again = run("2", "1", "h", "1", "b", "b", "5");
        assertFalse(again.contains("Owner username"));
        for (String value : new String[]{"Owner: Olena", "UNLISTED", "Max", "CLOSED", "Rental #1"})
            assertTrue(again.contains(value), again);
        try (var db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + dir.resolve("test.db"));
             var s = db.createStatement(); var rows = s.executeQuery("SELECT count(*) FROM users")) {
            assertEquals(2, rows.getInt(1));
        }
    }

    @Test void endOfInput() {
        assertTrue(run("Owner", "1").contains("Input closed."));
    }

    @Test void databaseErrorReturnsToMenu() throws Exception {
        run("Owner", "5");
        try (var db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + dir.resolve("test.db"));
             var s = db.createStatement()) {
            s.execute("CREATE TRIGGER stop BEFORE INSERT ON listed_items BEGIN SELECT RAISE(ABORT,'private'); END");
        }
        String result = run("1", "Bike", "", "10", "2", "5");
        assertTrue(result.contains("Database unavailable"));
        assertFalse(result.contains("private"));
        assertTrue(result.contains("My inventory"));
    }

    @Test void startupFailure() throws Exception {
        Files.createDirectory(dir.resolve("test.db"));
        assertTrue(run("owner").contains("Database unavailable"));
    }

    @Test void bothItemViewsIdentifyOwnerByUsername() {
        String output = run("Mira", "1", "Camera", "Lens", "35", "2", "1", "b", "b", "3", "1", "b", "b", "5");
        String details = "#1 Camera\nDescription: Lens\nCost per day: 35\nStatus: AVAILABLE\nOwner: Mira\nListed UTC: ";
        assertEquals(2, output.replace("\r\n", "\n").split(java.util.regex.Pattern.quote(details), -1).length - 1);
    }

    @Test void recordListFiltersOutRentedAndDelistedItems() {
        String output = run("Mira", "1", "Tent", "", "30", "1", "Bike", "", "20", "1", "Lamp", "", "5",
                "2", "1", "1", "3", "1", "1", "Alex", "2", "3", "b", "5");
        String lastList = output.substring(output.lastIndexOf("=== Available items ==="));
        assertTrue(lastList.contains("Lamp | 5/day"));
        assertFalse(lastList.contains("Tent"));
        assertFalse(lastList.contains("Bike"));
    }
}
