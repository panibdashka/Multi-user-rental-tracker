package dev.rentaltracker.transport;

import dev.rentaltracker.domain.Rental;
import dev.rentaltracker.domain.RentalValidator;
import dev.rentaltracker.domain.User;
import dev.rentaltracker.service.*;

public record RentalScreen(User user, ConsoleInput input, Pagination pages,
                           InventoryService inventory, RentalService rentals) {
    /** Other users' available items; the logged-in user is always the renter. */
    public void browse() {
        pages.browse("Listings", () -> inventory.listings(user.id()),
                item -> item.itemName() + " | " + item.costPerDay() + "/day | " + rentals.username(item.ownerId()),
                item -> {
                    input.showItem(item, rentals.username(item.ownerId()));
                    if (input.choose("1) Rent  b) Back: ", "1", "b").equals("b")) return false;
                    int days = RentalValidator.parseDays(input.read("Days: "));
                    Rental rental = rentals.rent(user.id(), item.itemId(), days);
                    input.out().println("Rented " + item.itemName() + ". Due UTC: " + rental.endTime());
                    return true;
                });
    }

    String label(Rental rental) {
        return inventory.owned(user.id(), rental.itemId()).itemName() + " | " + rentals.username(rental.renterId())
                + " | due UTC " + rental.endTime() + " | " + rental.status();
    }

    void details(Rental rental) {
        input.out().println("Rental #" + rental.rentalId() + " | " + label(rental)
                + " | start UTC " + rental.startTime() + " | returned UTC "
                + java.util.Objects.toString(rental.returnedAt(), "pending"));
    }

    public void showConfirmReturn() {
        pages.browse("Active rentals", () -> rentals.listActiveRentalsSortedByDueDate(user.id()), this::label, rental -> {
            details(rental);
            if (input.choose("1) Confirm return  b) Back: ", "1", "b").equals("b")) return false;
            rentals.confirmReturn(user.id(), rental.rentalId());
            input.out().println("Return confirmed.");
            return true;
        });
    }
}
