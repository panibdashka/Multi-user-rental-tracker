package dev.rentaltracker.transport;

import dev.rentaltracker.service.InventoryService;
import dev.rentaltracker.domain.*;

public record InventoryScreen(User user, ConsoleInput input, Pagination pages,
                              InventoryService inventory, RentalScreen rentals) {
    // Raw text goes straight to the validators; this screen checks nothing itself.
    public void list() {
        String name = input.read("Name: ");
        String description = input.read("Description: ");
        var cost = ItemValidator.parseCost(input.read("Cost per day: "));
        var item = inventory.listItem(user.id(), name, description, cost);
        input.out().println("Listed " + item.itemName());
    }

    public void show() {
        pages.browse("My inventory", () -> inventory.all(user.id()),
                item -> item.itemName() + " | " + item.status(), this::detail);
    }

    private boolean detail(Item item) {
        input.showItem(item, user.username());
        boolean unlisted = item.status() == ItemStatus.UNLISTED;
        String action = unlisted ? "Relist" : "Delist";
        String choice = input.choose("1) " + action + "  h) History  b) Back: ", "1", "h", "b");
        if (choice.equals("b")) return false;
        if (choice.equals("h")) {
            pages.browse("Rental history", () -> inventory.history(user.id(), item.itemId()), rentals::label, rental -> {
                rentals.details(rental);
                return false;
            });
            return false;
        }
        if (unlisted) inventory.relist(user.id(), item.itemId());
        else inventory.delist(user.id(), item.itemId());
        input.out().println(action + "ed " + item.itemName());
        return true;
    }
}
