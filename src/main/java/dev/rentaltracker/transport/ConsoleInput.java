package dev.rentaltracker.transport;

import java.io.*;
import java.util.NoSuchElementException;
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

    void showItem(Item item, String ownerName) {
        out.printf("#%d %s%nDescription: %s%nCost per day: %s%nStatus: %s%nOwner: %s%nListed UTC: %s%n",
                item.itemId(), item.itemName(), java.util.Objects.toString(item.description(), ""),
                item.costPerDay(), item.status(), ownerName, item.createdAt());
    }

    String choose(String prompt, String... choices) {
        while (true) {
            String answer = read(prompt).toLowerCase(java.util.Locale.ROOT);
            if (java.util.List.of(choices).contains(answer)) return answer;
            out.println("Invalid choice.");
        }
    }
}
