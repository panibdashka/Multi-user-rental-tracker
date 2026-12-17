package dev.rentaltracker.service;

import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.*;
import dev.rentaltracker.repository.exception.RecordNotFoundException;
import java.math.BigDecimal;
import java.util.List;

public final class InventoryService {
    private final ItemRepository items;
    private final RentalRepository rentals;
    private final Transactions transactions;
    private final ItemStateMachine states = new ItemStateMachine();

    public InventoryService(ItemRepository items, RentalRepository rentals, Transactions transactions) {
        this.items = items;
        this.rentals = rentals;
        this.transactions = transactions;
    }

    public Item listItem(long owner, String name, String description, BigDecimal cost) {
        Item.price(cost);
        return items.create(owner, User.validName(name), description, cost);
    }

    public List<Item> listInventory(long owner, int pageIndex) {
        if (pageIndex < 0 || pageIndex > Integer.MAX_VALUE / 5) throw new IllegalArgumentException("Invalid page");
        return items.findByOwner(owner, 5, pageIndex * 5);
    }

    public List<Item> all(long owner) { return items.findByOwner(owner, Integer.MAX_VALUE, 0); }

    public List<Item> available(long owner) {
        return items.findByOwnerAndStatus(owner, ItemStatus.AVAILABLE, Integer.MAX_VALUE, 0);
    }

    public Item detail(long owner, long id) {
        return items.findById(id).filter(item -> item.ownerId() == owner)
                .orElseThrow(() -> new RecordNotFoundException("Item not found"));
    }

    public List<Rental> history(long owner, long id) {
        return rentals.history(detail(owner, id).itemId());
    }

    // Called inside the same write transaction as any change to the rental.
    ItemStatus next(long owner, long id, ItemAction action) {
        return states.transition(detail(owner, id).status(), action, rentals.findActiveByItemId(id).isPresent());
    }

    void apply(long id, ItemStatus status) { items.updateStatus(id, status); }

    public void delist(long owner, long id) { change(owner, id, ItemAction.DELIST); }
    public void relist(long owner, long id) { change(owner, id, ItemAction.RELIST); }

    private void change(long owner, long id, ItemAction action) {
        transactions.write(() -> {
            apply(id, next(owner, id, action));
            return null;
        });
    }
}
