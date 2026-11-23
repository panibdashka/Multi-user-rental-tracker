// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.Item;
import dev.rentaltracker.domain.ItemStatus;
import dev.rentaltracker.repository.ItemRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public final class SqliteItemRepository implements ItemRepository {
    @Override public Optional<Item> findById(long itemId) {
        throw new UnsupportedOperationException("TODO: findById");
    }
    @Override public Item create(long ownerId, String name, String description, BigDecimal costPerDay) {
        throw new UnsupportedOperationException("TODO: create item");
    }
    @Override public List<Item> findByOwner(long ownerId, int limit, int offset) {
        throw new UnsupportedOperationException("TODO: findByOwner");
    }
    @Override public List<Item> findByOwnerAndStatus(long ownerId, ItemStatus status, int limit, int offset) {
        throw new UnsupportedOperationException("TODO: findByOwnerAndStatus");
    }
    @Override public void updateStatus(long itemId, ItemStatus status) {
        throw new UnsupportedOperationException("TODO: updateStatus");
    }
}
