package dev.rentaltracker;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class RentalTrackerApplicationTest {
    @Test void defaultsToPersonalDatabase() {
        org.junit.jupiter.api.Assertions.assertEquals(java.nio.file.Path.of("data/rental-tracker.db"),
                RentalTrackerApplication.databasePath(new String[0]));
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