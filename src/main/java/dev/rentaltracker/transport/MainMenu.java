package dev.rentaltracker.transport;

import dev.rentaltracker.repository.exception.RepositoryException;

public record MainMenu(ConsoleInput input, InventoryScreen inventory, RentalScreen rentals) {
    public void run() {
        while (true) {
            input.out().println("\n1. List an item\n2. View my inventory\n3. Record a rental\n4. Confirm a return\n5. Exit");
            try {
                switch (input.read("Choose: ")) {
                    case "1" -> inventory.list();
                    case "2" -> inventory.show();
                    case "3" -> rentals.showRecordRental();
                    case "4" -> rentals.showConfirmReturn();
                    case "5" -> { return; }
                    default -> input.out().println("Invalid choice.");
                }
            } catch (RepositoryException error) {
                new UserFacingErrorPresenter(input.out()).show(error);
            } catch (IllegalArgumentException | IllegalStateException error) {
                input.out().println(error.getMessage());
            }
        }
    }
}
