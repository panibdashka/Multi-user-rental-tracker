// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement Rental repository and transaction support; Initialize project structure and define layer contracts (existing GitLab Issue #2)
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.repository;

import dev.rentaltracker.domain.Rental;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** PROPOSED interface: confirm cross-repository transaction strategy first. */
public interface RentalRepository {
    Rental create(long itemId, long renterId, LocalDateTime startTime, LocalDateTime endTime);
    Optional<Rental> findById(long rentalId);
    Optional<Rental> findActiveByItemId(long itemId);
    List<Rental> findActiveByOwnerSortedByDueDate(long ownerId);
    void close(long rentalId, LocalDateTime returnedAt);
}
