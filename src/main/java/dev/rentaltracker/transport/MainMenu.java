package dev.rentaltracker.transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/** The main menu loop. Screens are passed in, so this class never touches Service or SQL. */
public final class MainMenu {
    private final BufferedReader in;
    private final PrintStream out;
    private final UserFacingErrorPresenter errors;
    private final Runnable listItem;
    private final Runnable viewInventory;
    private final Runnable browseListings;
    private final Runnable confirmReturn;

    public MainMenu(BufferedReader in, PrintStream out, UserFacingErrorPresenter errors, Runnable listItem,
                    Runnable viewInventory, Runnable browseListings, Runnable confirmReturn) {
        this.in = in;
        this.out = out;
        this.errors = errors;
        this.listItem = listItem;
        this.viewInventory = viewInventory;
        this.browseListings = browseListings;
        this.confirmReturn = confirmReturn;
    }

    /** Shows the menu until the user picks Exit or input ends. */
    public void run() {
        while (true) {
            out.println();
            out.println("=== Rental tracker ===");
            out.println("1) List an item");
            out.println("2) View my inventory");
            out.println("3) Browse listings");
            out.println("4) Confirm a return");
            out.println("5) Exit");
            out.print("> ");

            String line = readLine();
            if (line == null) { // input closed (Ctrl+D): treat as Exit instead of looping forever
                out.println();
                out.println("Goodbye!");
                return;
            }
            switch (line.trim()) {
                case "1" -> runSafely("item.list", listItem);
                case "2" -> runSafely("inventory.view", viewInventory);
                case "3" -> runSafely("listings.browse", browseListings);
                case "4" -> runSafely("rental.return", confirmReturn);
                case "5" -> {
                    out.println("Goodbye!");
                    return;
                }
                default -> out.println("Invalid option. Enter a number from 1 to 5.");
            }
        }
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    // A failing screen must not close the app: show a message and go back to the menu.
    private void runSafely(String op, Runnable action) {
        errors.attempt(op, () -> {
            action.run();
            return null;
        });
    }
}
