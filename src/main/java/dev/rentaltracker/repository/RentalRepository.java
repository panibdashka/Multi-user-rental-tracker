// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement Rental repository and transaction support; Initialize project structure and define layer contracts (existing GitLab Issue #2)

package dev.rentaltracker.repository;

import dev.rentaltracker.domain.Rental;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RentalRepository {
    Rental create(long itemId, long renterId, LocalDateTime startTime, LocalDateTime endTime);
    Optional<Rental> findById(long rentalId);
    Optional<Rental> findActiveByItemId(long itemId);
    List<Rental> findActiveByOwnerSortedByDueDate(long ownerId);
    List<Rental> history(long itemId);
    void close(long rentalId, LocalDateTime returnedAt);
}