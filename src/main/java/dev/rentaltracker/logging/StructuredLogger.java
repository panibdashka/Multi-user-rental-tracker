package dev.rentaltracker.logging;

import java.io.PrintWriter;
import java.time.Clock;
import java.time.temporal.ChronoUnit;

/**
 * Writes one line per event: {@code timestamp | LEVEL | event | key=value ...}.
 * Shared by every layer. Never pass a password, plain or hashed, as a field.
 */
public final class StructuredLogger {
    public enum Level { INFO, WARN, ERROR }

    private final PrintWriter out;
    private final Clock clock;

    /** {@code out} should autoflush so a crash does not lose the last entries. */
    public StructuredLogger(PrintWriter out, Clock clock) {
        this.out = out;
        this.clock = clock;
    }

    public void info(String event, Object... fields) { write(Level.INFO, event, fields); }
    public void warn(String event, Object... fields) { write(Level.WARN, event, fields); }
    public void error(String event, Object... fields) { write(Level.ERROR, event, fields); }

    /** @param fields alternating keys and values: {@code "item_id", 7, "renter_id", 3} */
    public synchronized void write(Level level, String event, Object... fields) {
        if (fields.length % 2 != 0) throw new IllegalArgumentException("Log fields must be key/value pairs");
        var line = new StringBuilder()
                .append(clock.instant().truncatedTo(ChronoUnit.SECONDS)).append(" | ")
                .append(String.format("%-5s", level)).append(" | ")
                .append(String.format("%-17s", event)).append(" |");
        for (int i = 0; i < fields.length; i += 2) {
            line.append(' ').append(fields[i]).append('=').append(clean(fields[i + 1]));
        }
        out.println(line);
        out.flush();
    }

    // Values can come from users: keep every entry on one line and its fields unambiguous.
    private static String clean(Object value) {
        return String.valueOf(value).replaceAll("[\\s|=]", "_");
    }
}
