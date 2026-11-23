// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement rental and return services
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.service;

import dev.rentaltracker.domain.Rental;
import java.util.List;

public final class RentalService {
    public Rental recordRental(long ownerId, long itemId, String renterName, int durationDays) {
        // TODO: Check availability, reuse/create renter, compute due date.
        // IMPORTANT: rental creation and item status update MUST be atomic.
        throw new UnsupportedOperationException("TODO: Implement recordRental");
    }

    public List<Rental> listActiveRentalsSortedByDueDate(long ownerId) {
        // TODO: Active rentals only, sorted by end time.
        throw new UnsupportedOperationException("TODO: Implement active rentals listing");
    }

    public void confirmReturn(long ownerId, long rentalId) {
        // TODO: Set returnedAt, close rental, restore AVAILABLE unless delisted.
        // IMPORTANT: close rental and item status change MUST be atomic.
        throw new UnsupportedOperationException("TODO: Implement confirmReturn");
    }
}
