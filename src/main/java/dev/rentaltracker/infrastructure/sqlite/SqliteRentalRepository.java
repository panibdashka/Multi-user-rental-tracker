// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement Rental repository and transaction support
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.Rental;
import dev.rentaltracker.repository.RentalRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class SqliteRentalRepository implements RentalRepository {
    @Override public Rental create(long itemId, long renterId, LocalDateTime startTime, LocalDateTime endTime) {
        throw new UnsupportedOperationException("TODO: create rental");
    }
    @Override public Optional<Rental> findById(long rentalId) {
        throw new UnsupportedOperationException("TODO: findById");
    }
    @Override public Optional<Rental> findActiveByItemId(long itemId) {
        throw new UnsupportedOperationException("TODO: findActiveByItemId");
    }
    @Override public List<Rental> findActiveByOwnerSortedByDueDate(long ownerId) {
        throw new UnsupportedOperationException("TODO: findActiveByOwnerSortedByDueDate");
    }
    @Override public void close(long rentalId, LocalDateTime returnedAt) {
        throw new UnsupportedOperationException("TODO: close rental");
    }
}
