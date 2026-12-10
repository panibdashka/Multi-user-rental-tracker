package dev.rentaltracker.transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** One numbered, paged list used for inventory, available items and active rentals. */
public final class Pagination {
    public static final int PAGE_SIZE = 5;

    private final BufferedReader in;
    private final PrintStream out;

    public Pagination(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Number of pages needed for {@code size} entries (0 for an empty list). */
    public static int pageCount(int size) {
        return (size + PAGE_SIZE - 1) / PAGE_SIZE;
    }

    /** Entries of the 0-based page {@code pageIndex}; at most {@link #PAGE_SIZE}. */
    public static <T> List<T> page(List<T> items, int pageIndex) {
        int pages = pageCount(items.size());
        if (pageIndex < 0 || (pageIndex >= pages && !(pages == 0 && pageIndex == 0))) {
            throw new IllegalArgumentException("Page " + pageIndex + " does not exist");
        }
        int from = pageIndex * PAGE_SIZE;
        return List.copyOf(items.subList(from, Math.min(from + PAGE_SIZE, items.size())));
    }

    /**
     * Shows the list until the user picks Back.
     *
     * @param items reloaded after every detail view, so a rented or returned entry disappears
     * @param openDetail shows one entry; returns true to go to the main menu, false to come back
     *     to the same page of the list
     */
    public <T> void browse(String title, Supplier<List<T>> items, Function<T, String> label,
                           Predicate<T> openDetail) {
        int pageIndex = 0;
        while (true) {
            List<T> all = items.get();
            out.println();
            out.println("=== " + title + " ===");
            if (all.isEmpty()) {
                out.println("Nothing to show here yet.");
                return;
            }
            int pages = pageCount(all.size());
            pageIndex = Math.min(pageIndex, pages - 1); // the list may have shrunk after a detail view
            List<T> shown = page(all, pageIndex);
            int first = pageIndex * PAGE_SIZE + 1;
            for (int i = 0; i < shown.size(); i++) {
                out.println((first + i) + ") " + label.apply(shown.get(i)));
            }
            out.println("Page " + (pageIndex + 1) + " of " + pages);
            boolean hasPrevious = pageIndex > 0;
            boolean hasNext = pageIndex < pages - 1;
            if (hasPrevious) out.println("p) Previous page");
            if (hasNext) out.println("n) Next page");
            out.println("b) Back to main menu");
            out.print("Choose: ");

            String line = readLine();
            if (line == null) return;
            String choice = line.trim().toLowerCase();
            if (choice.equals("b")) return;
            if (choice.equals("n") && hasNext) {
                pageIndex++;
            } else if (choice.equals("p") && hasPrevious) {
                pageIndex--;
            } else {
                Integer number = parse(choice);
                if (number != null && number >= first && number < first + shown.size()) {
                    if (openDetail.test(shown.get(number - first))) return;
                } else {
                    out.println("Invalid choice. Enter a number from " + first + " to "
                            + (first + shown.size() - 1) + (hasPrevious ? ", p" : "")
                            + (hasNext ? ", n" : "") + " or b.");
                }
            }
        }
    }

    private static Integer parse(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
