package dev.rentaltracker;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.Map;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class RentalTrackerApplicationTest {
    @Test void defaultsToPersonalDatabase() {
        assertEquals(Path.of("data/rental-tracker.db"), RentalTrackerApplication.databasePath(new String[0], Map.of()));
        assertEquals(Path.of("data/rental-tracker.db"),
                RentalTrackerApplication.databasePath(new String[0], Map.of("RENTAL_DB_PATH", " ")));
    }

    @Test void readsPathsFromEnvironmentAndArgumentWins() {
        var env = Map.of("RENTAL_DB_PATH", "/data/db/app.db", "RENTAL_LOG_PATH", "/data/logs/app.log");
        assertEquals(Path.of("/data/db/app.db"), RentalTrackerApplication.databasePath(new String[0], env));
        assertEquals(Path.of("other.db"), RentalTrackerApplication.databasePath(new String[]{"other.db"}, env));
        assertEquals(Path.of("/data/logs/app.log"), RentalTrackerApplication.logPath(Path.of("x.db"), env));
        assertEquals(Path.of("dir/x.db").toAbsolutePath().getParent().resolve("app.log"),
                RentalTrackerApplication.logPath(Path.of("dir/x.db"), Map.of()));
    }

    @Test void logCanLiveInItsOwnDirectory(@org.junit.jupiter.api.io.TempDir Path dir) throws Exception {
        var out = new ByteArrayOutputStream();
        RentalTrackerApplication.run(dir.resolve("db/app.db"), dir.resolve("logs/app.log"),
                new java.io.BufferedReader(new java.io.StringReader("2\nmari\npw\n5\n")), new PrintStream(out));
        assertTrue(out.toString().contains("Account created"));
        assertTrue(java.nio.file.Files.readString(dir.resolve("logs/app.log")).contains("user.registered"));
        assertTrue(java.nio.file.Files.exists(dir.resolve("db/app.db")));
        assertFalse(java.nio.file.Files.exists(dir.resolve("db/app.log")));
    }
    @Test
    void mainPrintsStartupBanner(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) {
        PrintStream originalOut = System.out;
        var originalIn = System.in;
        System.setIn(new java.io.ByteArrayInputStream("2\nowner\npassword\n5\n".getBytes()));
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            RentalTrackerApplication.main(new String[]{dir.resolve("cli.db").toString()});
        } finally {
            System.setOut(originalOut);
            System.setIn(originalIn);
        }
        assertTrue(captured.toString(StandardCharsets.UTF_8).contains("=== Rental tracker ==="));
        assertTrue(captured.toString(StandardCharsets.UTF_8).contains("1) List an item"));
        assertTrue(captured.toString(StandardCharsets.UTF_8).contains("Goodbye!"));
    }
}