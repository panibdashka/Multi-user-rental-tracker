package dev.rentaltracker.transport;

import dev.rentaltracker.repository.exception.RepositoryException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/** The main menu loop. Screens are passed in, so this class never touches Service or SQL. */
public final class MainMenu {
    private final BufferedReader in;
    private final PrintStream out;
    private final Runnable listItem;
    private final Runnable viewInventory;
    private final Runnable recordRental;
    private final Runnable confirmReturn;

    public MainMenu(BufferedReader in, PrintStream out, Runnable listItem, Runnable viewInventory,
                    Runnable recordRental, Runnable confirmReturn) {
        this.in = in;
        this.out = out;
        this.listItem = listItem;
        this.viewInventory = viewInventory;
        this.recordRental = recordRental;
        this.confirmReturn = confirmReturn;
    }

    /** Shows the menu until the user picks Exit or input ends. */
    public void run() {
        while (true) {
            out.println();
            out.println("=== Rental tracker ===");
            out.println("1) List an item");
            out.println("2) View my inventory");
            out.println("3) Record a rental");
            out.println("4) Confirm a return");
            out.println("5) Exit");
            out.print("Choose an option: ");

            String line = readLine();
            if (line == null) { // input closed (Ctrl+D): treat as Exit instead of looping forever
                out.println();
                out.println("Goodbye!");
                return;
            }
            switch (line.trim()) {
                case "1" -> runSafely(listItem);
                case "2" -> runSafely(viewInventory);
                case "3" -> runSafely(recordRental);
                case "4" -> runSafely(confirmReturn);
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
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (RepositoryException e) {
            new UserFacingErrorPresenter(out).show(e);
        } catch (IllegalStateException | IllegalArgumentException e) {
            out.println("Something went wrong: " + e.getMessage());
        }
    }
}
