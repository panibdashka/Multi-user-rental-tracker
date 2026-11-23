// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement account and inventory services
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.service;

import dev.rentaltracker.domain.Item;
import java.math.BigDecimal;
import java.util.List;

public final class InventoryService {
    public Item listItem(long ownerId, String name, String description, BigDecimal costPerDay) {
        // TODO: Validate input, create an AVAILABLE listing via repository.
        throw new UnsupportedOperationException("TODO: Implement listing");
    }

    public List<Item> listInventory(long ownerId, int pageIndex) {
        // TODO: Owner-only inventory, stable 5-item pagination agreed with CLI.
        throw new UnsupportedOperationException("TODO: Implement inventory lookup");
    }

    public void delist(long ownerId, long itemId) {
        // TODO: Apply ItemStateMachine; rented items may be delisted.
        throw new UnsupportedOperationException("TODO: Implement delist");
    }

    public void relist(long ownerId, long itemId) {
        // TODO: Reject relist if the item is still out on an active rental.
        throw new UnsupportedOperationException("TODO: Implement relist");
    }
}
