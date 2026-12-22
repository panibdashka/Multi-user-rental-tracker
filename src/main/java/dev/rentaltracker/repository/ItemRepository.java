// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories; Initialize project structure and define layer contracts (existing GitLab Issue #2)

package dev.rentaltracker.repository;

import dev.rentaltracker.domain.Item;
import dev.rentaltracker.domain.ItemStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    Optional<Item> findById(long itemId);
    Item create(long ownerId, String name, String description, BigDecimal costPerDay);
    List<Item> findByOwner(long ownerId, int limit, int offset);
    List<Item> findAvailableNotOwnedBy(long userId);
    List<Item> findByOwnerAndStatus(long ownerId, ItemStatus status, int limit, int offset);
    void updateStatus(long itemId, ItemStatus status);
}