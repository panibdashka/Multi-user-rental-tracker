package dev.rentaltracker.transport;

import dev.rentaltracker.service.InventoryService;
import dev.rentaltracker.domain.*;

public record InventoryScreen(long owner, ConsoleInput input, Pagination pages,
                              InventoryService inventory, RentalScreen rentals) {
    public void list() {
        var item = inventory.listItem(owner, input.readNonBlank("Name: "), input.read("Description: "), input.price());
        input.out().println("Listed " + item.itemName());
    }

    public void show() {
        pages.browse("My inventory", () -> inventory.all(owner),
                item -> item.itemName() + " | " + item.status(), this::detail);
    }

    private boolean detail(Item item) {
        input.out().printf("#%d %s | owner #%d | %s | %s/day | %s%n%s%n", item.itemId(), item.itemName(),
                item.ownerId(), item.status(), item.costPerDay(), item.createdAt(),
                java.util.Objects.toString(item.description(), ""));
        boolean unlisted = item.status() == ItemStatus.UNLISTED;
        String action = unlisted ? "Relist" : "Delist";
        String choice = input.choose("1) " + action + "  h) History  b) Back: ", "1", "h", "b");
        if (choice.equals("b")) return false;
        if (choice.equals("h")) {
            pages.browse("Rental history", () -> inventory.history(owner, item.itemId()), rentals::label, rental -> {
                rentals.details(rental);
                return false;
            });
            return false;
        }
        if (unlisted) inventory.relist(owner, item.itemId());
        else inventory.delist(owner, item.itemId());
        input.out().println(action + "ed " + item.itemName());
        return true;
    }
}
