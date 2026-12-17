package dev.rentaltracker.transport;

import dev.rentaltracker.service.InventoryService;
import dev.rentaltracker.domain.*;

public record InventoryScreen(User owner, ConsoleInput input, Pagination pages,
                              InventoryService inventory, RentalScreen rentals) {
    public void list() {
        var item = inventory.listItem(owner.id(), input.readNonBlank("Name: "), input.read("Description: "), input.price());
        input.out().println("Listed " + item.itemName());
    }

    public void show() {
        pages.browse("My inventory", () -> inventory.all(owner.id()),
                item -> item.itemName() + " | " + item.status(), this::detail);
    }

    private boolean detail(Item item) {
        input.showItem(item, owner);
        boolean unlisted = item.status() == ItemStatus.UNLISTED;
        String action = unlisted ? "Relist" : "Delist";
        String choice = input.choose("1) " + action + "  h) History  b) Back: ", "1", "h", "b");
        if (choice.equals("b")) return false;
        if (choice.equals("h")) {
            pages.browse("Rental history", () -> inventory.history(owner.id(), item.itemId()), rentals::label, rental -> {
                rentals.details(rental);
                return false;
            });
            return false;
        }
        if (unlisted) inventory.relist(owner.id(), item.itemId());
        else inventory.delist(owner.id(), item.itemId());
        input.out().println(action + "ed " + item.itemName());
        return true;
    }
}
