package dev.rentaltracker.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainMenuTest {
    private final List<String> calls = new ArrayList<>();
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private String run(String input) {
        return run(new BufferedReader(new StringReader(input)));
    }

    private static UserFacingErrorPresenter errors(PrintStream out) {
        return new UserFacingErrorPresenter(out, new dev.rentaltracker.logging.StructuredLogger(
                new java.io.PrintWriter(java.io.Writer.nullWriter()), java.time.Clock.systemUTC()));
    }

    private String run(BufferedReader in) {
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new MainMenu(in, out, errors(out),
                () -> calls.add("list"),
                () -> calls.add("inventory"),
                () -> calls.add("rent"),
                () -> calls.add("return")).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void showsAllMenuOptions() {
        String text = run("5\n");
        assertTrue(text.contains("=== Rental tracker ==="));
        assertTrue(text.contains("1) List an item"));
        assertTrue(text.contains("2) View my inventory"));
        assertTrue(text.contains("3) Browse listings"));
        assertTrue(text.contains("4) Confirm a return"));
        assertTrue(text.contains("5) Exit"));
    }

    @Test
    void eachOptionRunsItsActionAndReturnsToMenu() {
        String text = run("1\n2\n3\n4\n5\n");
        assertEquals(List.of("list", "inventory", "rent", "return"), calls);
        assertEquals(5, text.split("=== Rental tracker ===", -1).length - 1);
    }

    @Test
    void exitStopsWithoutRunningActions() {
        String text = run("5\n1\n");
        assertTrue(calls.isEmpty());
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void acceptsChoiceWithSurroundingSpaces() {
        run("  3 \n5\n");
        assertEquals(List.of("rent"), calls);
    }

    @Test
    void invalidAndBlankInputKeepsMenuRunning() {
        String text = run("abc\n\n9\n0\n2\n5\n");
        assertEquals(List.of("inventory"), calls);
        assertEquals(4, text.split("Invalid option", -1).length - 1);
    }

    @Test
    void endOfInputExitsCleanly() {
        String text = run("1\n");
        assertEquals(List.of("list"), calls);
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void failingActionShowsMessageAndReturnsToMenu() {
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new MainMenu(new BufferedReader(new StringReader("1\n2\n5\n")), out, errors(out),
                () -> { throw new IllegalStateException("Cannot relist an item that is rented"); },
                () -> calls.add("inventory"), () -> {}, () -> {}).run();
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Cannot relist an item that is rented."));
        assertEquals(List.of("inventory"), calls);
    }

    @Test
    void inputClosedInsideAScreenIsNotSwallowed() {
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        var menu = new MainMenu(new BufferedReader(new StringReader("1\n")), out, errors(out),
                () -> { throw new java.util.NoSuchElementException("Input closed"); }, () -> {}, () -> {}, () -> {});
        org.junit.jupiter.api.Assertions.assertThrows(java.util.NoSuchElementException.class, menu::run);
    }

    @Test
    void readErrorExitsCleanly() {
        Reader broken = new Reader() {
            @Override public int read(char[] buf, int off, int len) throws IOException {
                throw new IOException("closed");
            }
            @Override public void close() {}
        };
        String text = run(new BufferedReader(broken));
        assertTrue(text.contains("Goodbye!"));
    }
}
