package dev.rentaltracker.service;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.exception.*;
import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RentalServiceTest extends DatabaseTest {
    InventoryService inventory;
    RentalService service;

    @BeforeEach void prepare() {
        users.create("owner");
        inventory = new InventoryService(items, rentals, tx);
        service = new RentalService(inventory, rentals, users, tx, Clock.systemUTC());
        inventory.listItem(1, "Bike", "", BigDecimal.ONE);
    }

    @Test void dueOrderAndReturns() throws Exception {
        inventory.listItem(1, "Helmet", "", BigDecimal.TEN);
        var bike = service.recordRental(1, 1, "Alex", 3);
        var helmet = service.recordRental(1, 2, " Alex ", 1);
        assertEquals("rented", scalar("SELECT status FROM listed_items WHERE item_id=1"));
        assertEquals(bike.startTime().plusDays(3), bike.endTime());
        assertEquals(bike.renterId(), helmet.renterId());
        assertEquals(java.util.List.of(helmet, bike), service.listActiveRentalsSortedByDueDate(1));
        assertThrows(IllegalStateException.class, () -> service.recordRental(1, 1, "Sam", 1));
        assertThrows(RecordNotFoundException.class, () -> service.confirmReturn(2, 1));
        service.confirmReturn(1, 1);
        assertEquals("available", scalar("SELECT status FROM listed_items WHERE item_id=1"));
        assertThrows(RecordNotFoundException.class, () -> service.confirmReturn(1, 1));
        inventory.delist(1, 2);
        assertThrows(IllegalStateException.class, () -> inventory.relist(1, 2));
        service.confirmReturn(1, 2);
        assertEquals("unlisted", scalar("SELECT status FROM listed_items WHERE item_id=2"));
        assertEquals("2", scalar("SELECT count(*) FROM rentals WHERE status='closed' AND returned_at IS NOT NULL"));
        assertThrows(IllegalStateException.class, () -> service.recordRental(1, 2, "Alex", 1));
        inventory.relist(1, 2);
        assertEquals(2, inventory.available(1).size());
    }

    @Test void rejectsInvalidRequest() {
        var missingRenter = new Rental(1, 1, 999, LocalDateTime.MIN, LocalDateTime.MAX, null, RentalStatus.ACTIVE);
        assertThrows(RecordNotFoundException.class, () -> service.renterName(missingRenter));
        assertThrows(IllegalArgumentException.class, () -> service.recordRental(1, 1, "A", 0));
        assertThrows(IllegalArgumentException.class, () -> service.recordRental(1, 1, "A", Integer.MAX_VALUE));
        assertThrows(RecordNotFoundException.class, () -> service.recordRental(2, 1, "A", 1));
        assertThrows(RecordNotFoundException.class, () -> service.confirmReturn(1, 99));
    }

    @Test void rollsBackBothWorkflows() throws Exception {
        try (var statement = db.createStatement()) {
            String trigger = "CREATE TRIGGER block BEFORE UPDATE ON listed_items BEGIN SELECT RAISE(ABORT,'stop'); END";
            statement.execute(trigger);
            assertThrows(RepositoryException.class, () -> service.recordRental(1, 1, "Alex", 1));
            assertEquals("1", scalar("SELECT count(*) FROM users"));
            assertEquals("0", scalar("SELECT count(*) FROM rentals"));
            statement.execute("DROP TRIGGER block");
            service.recordRental(1, 1, "Alex", 1);
            statement.execute(trigger);
            assertThrows(RepositoryException.class, () -> service.confirmReturn(1, 1));
            assertEquals("active", scalar("SELECT status FROM rentals WHERE returned_at IS NULL"));
            assertEquals("rented", scalar("SELECT status FROM listed_items"));
        }
    }
}
