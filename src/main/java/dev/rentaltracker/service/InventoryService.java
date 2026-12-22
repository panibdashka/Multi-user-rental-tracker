package dev.rentaltracker.service;

import dev.rentaltracker.domain.*;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.repository.*;
import dev.rentaltracker.repository.exception.RecordNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class InventoryService {
    private final ItemRepository items;
    private final RentalRepository rentals;
    private final Transactions transactions;
    private final StructuredLogger log;
    private final ItemStateMachine states = new ItemStateMachine();

    public InventoryService(ItemRepository items, RentalRepository rentals, Transactions transactions,
                            StructuredLogger log) {
        this.items = items;
        this.rentals = rentals;
        this.transactions = transactions;
        this.log = log;
    }

    public Item listItem(long owner, String name, String description, BigDecimal cost) {
        Item item = items.create(owner, ItemValidator.validate(name, cost), description, cost);
        log.info("item.listed", "item_id", item.itemId(), "owner_id", owner);
        return item;
    }

    public List<Item> listInventory(long owner, int pageIndex) {
        if (pageIndex < 0 || pageIndex > Integer.MAX_VALUE / 5) throw new IllegalArgumentException("Invalid page");
        return items.findByOwner(owner, 5, pageIndex * 5);
    }

    public List<Item> all(long owner) { return items.findByOwner(owner, Integer.MAX_VALUE, 0); }

    /** Available items of every other user. */
    public List<Item> listings(long user) { return items.findAvailableNotOwnedBy(user); }

    Optional<Item> byId(long id) { return items.findById(id); }

    /**
     * The ownership check: the item's owner_id must be the logged-in user. Every change to an item
     * goes through here, whatever the menu offered.
     */
    public Item owned(long user, long id) {
        Item item = byId(id).orElseThrow(() -> new RecordNotFoundException("Item not found"));
        if (item.ownerId() != user) {
            throw new AccessDeniedException("not_owner", "you can only change items you own",
                    "user_id", user, "item_id", id);
        }
        return item;
    }

    public List<Rental> history(long owner, long id) {
        return rentals.history(owned(owner, id).itemId());
    }

    // Called inside the same write transaction as any change to the rental.
    ItemStatus next(Item item, ItemAction action) {
        return states.transition(item.status(), action, rentals.findActiveByItemId(item.itemId()).isPresent());
    }

    void apply(long id, ItemStatus status) { items.updateStatus(id, status); }

    public void delist(long owner, long id) { change(owner, id, ItemAction.DELIST, "item.delisted"); }
    public void relist(long owner, long id) { change(owner, id, ItemAction.RELIST, "item.relisted"); }

    private void change(long owner, long id, ItemAction action, String event) {
        transactions.write(() -> {
            apply(id, next(owned(owner, id), action));
            return null;
        });
        log.info(event, "item_id", id, "owner_id", owner);
    }
}
