package dev.rentaltracker.service;

import dev.rentaltracker.domain.*;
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

    public RentalService(InventoryService inventory, RentalRepository rentals, UserRepository users,
                         Transactions transactions, Clock clock) {
        this.inventory = inventory;
        this.rentals = rentals;
        this.users = users;
        this.transactions = transactions;
        this.clock = clock;
    }

    public Rental recordRental(long owner, long id, String renterName, int durationDays) {
        String name = User.validName(renterName);
        if (durationDays <= 0) throw new IllegalArgumentException("Duration must be positive");
        return transactions.write(() -> {
            ItemStatus next = inventory.next(owner, id, ItemAction.RENT);
            LocalDateTime start = LocalDateTime.now(clock);
            LocalDateTime end = start.plusDays(durationDays);
            if (end.getYear() > 9999) throw new IllegalArgumentException("Due date exceeds year 9999");
            User renter = users.findByUsername(name).orElseGet(() -> users.create(name));
            Rental result = rentals.create(id, renter.id(), start, end);
            inventory.apply(id, next);
            return result;
        });
    }

    public List<Rental> listActiveRentalsSortedByDueDate(long owner) {
        return rentals.findActiveByOwnerSortedByDueDate(owner);
    }

    public String renterName(Rental rental) {
        return users.findById(rental.renterId()).orElseThrow(
                () -> new RecordNotFoundException("Renter not found")).username();
    }

    public void confirmReturn(long owner, long rentalId) {
        transactions.write(() -> {
            Rental rental = rentals.findById(rentalId).filter(r -> r.status() == RentalStatus.ACTIVE)
                    .orElseThrow(() -> new RecordNotFoundException("Active rental not found"));
            ItemStatus next = inventory.next(owner, rental.itemId(), ItemAction.RETURN);
            rentals.close(rentalId, LocalDateTime.now(clock));
            inventory.apply(rental.itemId(), next);
            return null;
        });
    }
}
