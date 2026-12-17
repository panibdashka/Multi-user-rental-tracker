package dev.rentaltracker.transport;

import dev.rentaltracker.domain.Rental;
import dev.rentaltracker.service.*;

public record RentalScreen(long owner, ConsoleInput input, Pagination pages,
                           InventoryService inventory, RentalService rentals) {
    public void showRecordRental() {
        pages.browse("Available items", () -> inventory.available(owner),
                item -> item.itemName() + " | " + item.costPerDay() + "/day", item -> {
                    input.out().println(item.itemName() + " " + java.util.Objects.toString(item.description(), ""));
                    if (input.choose("1) Rent  b) Back: ", "1", "b").equals("b")) return false;
                    Rental rental = rentals.recordRental(owner, item.itemId(), input.readNonBlank("Renter: "),
                            input.readPositiveInt("Days: "));
                    input.out().println("Rental recorded. Due UTC: " + rental.endTime());
                    return true;
                });
    }

    String label(Rental rental) {
        return inventory.detail(owner, rental.itemId()).itemName() + " | " + rentals.renterName(rental)
                + " | due UTC " + rental.endTime() + " | " + rental.status();
    }

    void details(Rental rental) {
        input.out().println("Rental #" + rental.rentalId() + " | " + label(rental)
                + " | start UTC " + rental.startTime() + " | returned UTC "
                + java.util.Objects.toString(rental.returnedAt(), "pending"));
    }

    public void showConfirmReturn() {
        pages.browse("Active rentals", () -> rentals.listActiveRentalsSortedByDueDate(owner), this::label, rental -> {
            details(rental);
            if (input.choose("1) Confirm return  b) Back: ", "1", "b").equals("b")) return false;
            rentals.confirmReturn(owner, rental.rentalId());
            input.out().println("Return confirmed.");
            return true;
        });
    }
}
