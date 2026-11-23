// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories; Initialize project structure and define layer contracts (existing GitLab Issue #2)
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.repository;

import dev.rentaltracker.domain.Item;
import dev.rentaltracker.domain.ItemStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** PROPOSED interface: agree signatures with Team Lead and CLI developer. */
public interface ItemRepository {
    Optional<Item> findById(long itemId);
    Item create(long ownerId, String name, String description, BigDecimal costPerDay);
    List<Item> findByOwner(long ownerId, int limit, int offset);
    List<Item> findByOwnerAndStatus(long ownerId, ItemStatus status, int limit, int offset);
    void updateStatus(long itemId, ItemStatus status);
}
