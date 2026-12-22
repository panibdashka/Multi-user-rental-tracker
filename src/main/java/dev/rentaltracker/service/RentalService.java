package dev.rentaltracker.service;

import dev.rentaltracker.domain.*;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.repository.*;
import dev.rentaltracker.repository.exception.RecordNotFoundException;
import java.time.*;
import java.util.List;

public final class RentalService {
    private final InventoryService inventory;
    private final RentalRepository rentals;
    private final UserRepository users;
    private final Transactions transactions;
    private final Clock clock;
    private final StructuredLogger log;

    public RentalService(InventoryService inventory, RentalRepository rentals, UserRepository users,
                         Transactions transactions, Clock clock, StructuredLogger log) {
        this.inventory = inventory;
        this.rentals = rentals;
        this.users = users;
        this.transactions = transactions;
        this.clock = clock;
        this.log = log;
    }

    /** Rents someone else's item to the logged-in user. */
    public Rental rent(long renter, long itemId, int durationDays) {
        Rental rental = transactions.write(() -> {
            Item item = RentalValidator.validate(renter, inventory.byId(itemId), durationDays);
            ItemStatus next = inventory.next(item, ItemAction.RENT);
            LocalDateTime start = LocalDateTime.now(clock);
            LocalDateTime end = start.plusDays(durationDays);
            if (end.getYear() > 9999) {
                throw new ValidationException("Rental", "duration", "too_long", "rental duration is too long");
            }
            Rental created = rentals.create(itemId, renter, start, end);
            inventory.apply(itemId, next);
            return created;
        });
        log.info("rental.created", "rental_id", rental.rentalId(), "item_id", itemId, "renter_id", renter);
        return rental;
    }

    public List<Rental> listActiveRentalsSortedByDueDate(long owner) {
        return rentals.findActiveByOwnerSortedByDueDate(owner);
    }

    public String username(long userId) {
        return users.findById(userId).orElseThrow(() -> new RecordNotFoundException("User not found")).username();
    }

    public void confirmReturn(long owner, long rentalId) {
        long itemId = transactions.write(() -> {
            Rental rental = rentals.findById(rentalId).filter(r -> r.status() == RentalStatus.ACTIVE)
                    .orElseThrow(() -> new RecordNotFoundException("Active rental not found"));
            Item item = inventory.owned(owner, rental.itemId());
            ItemStatus next = inventory.next(item, ItemAction.RETURN);
            rentals.close(rentalId, LocalDateTime.now(clock));
            inventory.apply(item.itemId(), next);
            return item.itemId();
        });
        log.info("return.confirmed", "rental_id", rentalId, "item_id", itemId, "owner_id", owner);
    }
}
