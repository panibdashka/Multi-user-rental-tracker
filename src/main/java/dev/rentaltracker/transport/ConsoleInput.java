package dev.rentaltracker.transport;

import java.io.*;
import java.util.NoSuchElementException;
import java.math.BigDecimal;
import dev.rentaltracker.domain.Item;

public record ConsoleInput(BufferedReader in, PrintStream out) {
    public String read(String prompt) {
        out.print(prompt);
        try {
            String line = in.readLine();
            if (line == null) throw new NoSuchElementException("Input closed");
            return line.strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String value = read(prompt);
            if (!value.isBlank()) return value;
            out.println("A value is required.");
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            try {
                int value = Integer.parseInt(read(prompt));
                if (value > 0) return value;
            } catch (NumberFormatException ignored) {
                // Retry the same field for invalid text and overflow.
            }
            out.println("Enter a positive integer.");
        }
    }

    BigDecimal price() {
        while (true) {
            String text = read("Daily price (whole units): ");
            if (text.matches("[0-9]{1,19}")) {
                try {
                    return BigDecimal.valueOf(Item.price(new BigDecimal(text)));
                } catch (IllegalArgumentException ignored) {
                    // Zero or out of range.
                }
            }
            out.println("Invalid daily price.");
        }
    }

    String choose(String prompt, String... choices) {
        while (true) {
            String answer = read(prompt).toLowerCase(java.util.Locale.ROOT);
            if (java.util.List.of(choices).contains(answer)) return answer;
            out.println("Invalid choice.");
        }
    }
}
