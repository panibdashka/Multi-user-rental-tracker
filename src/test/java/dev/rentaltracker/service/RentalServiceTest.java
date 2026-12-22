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
    User owner;
    User renter;

    @BeforeEach void prepare() {
        owner = user("owner");
        renter = user("renter");
        inventory = new InventoryService(items, rentals, tx, log);
        service = new RentalService(inventory, rentals, users, tx, Clock.systemUTC(), log);
        inventory.listItem(owner.id(), "Bike", "", BigDecimal.ONE);
    }

    @Test void rentingRecordsTheSessionUserAsRenter() throws Exception {
        var rental = service.rent(renter.id(), 1, 3);
        assertEquals(String.valueOf(renter.id()), scalar("SELECT renter_id FROM rentals WHERE rental_id=" + rental.rentalId()));
        assertEquals("rented", scalar("SELECT status FROM listed_items WHERE item_id=1"));
        assertEquals(rental.startTime().plusDays(3), rental.endTime());
        assertTrue(logText.toString().contains("rental.created    | rental_id=1 item_id=1 renter_id=" + renter.id()));
    }

    @Test void cannotRentOwnItemEvenAroundTheList() throws Exception {
        var error = assertThrows(ValidationException.class, () -> service.rent(owner.id(), 1, 1));
        assertEquals("own_item", error.reason());
        assertEquals("0", scalar("SELECT count(*) FROM rentals"));
        assertEquals("available", scalar("SELECT status FROM listed_items"));
    }

    @Test void rejectsBadDurationAndMissingItem() throws Exception {
        assertEquals("zero", assertThrows(ValidationException.class, () -> service.rent(renter.id(), 1, 0)).reason());
        assertEquals("negative", assertThrows(ValidationException.class, () -> service.rent(renter.id(), 1, -2)).reason());
        assertEquals("too_long", assertThrows(ValidationException.class,
                () -> service.rent(renter.id(), 1, Integer.MAX_VALUE)).reason());
        assertEquals("not_found", assertThrows(ValidationException.class, () -> service.rent(renter.id(), 99, 1)).reason());
        assertEquals("0", scalar("SELECT count(*) FROM rentals"));
    }

    @Test void cannotRentRentedOrUnlistedItems() {
        service.rent(renter.id(), 1, 1);
        assertThrows(IllegalStateException.class, () -> service.rent(user("third").id(), 1, 1));
        inventory.listItem(owner.id(), "Lamp", "", BigDecimal.ONE);
        inventory.delist(owner.id(), 2);
        assertThrows(IllegalStateException.class, () -> service.rent(renter.id(), 2, 1));
    }

    @Test void ownerConfirmsReturnAndItemComesBack() throws Exception {
        inventory.listItem(owner.id(), "Helmet", "", BigDecimal.TEN);
        var bike = service.rent(renter.id(), 1, 3);
        var helmet = service.rent(renter.id(), 2, 1);
        assertEquals(java.util.List.of(helmet, bike), service.listActiveRentalsSortedByDueDate(owner.id()));
        service.confirmReturn(owner.id(), bike.rentalId());
        assertEquals("available", scalar("SELECT status FROM listed_items WHERE item_id=1"));
        assertEquals("closed", scalar("SELECT status FROM rentals WHERE rental_id=1"));
        assertThrows(RecordNotFoundException.class, () -> service.confirmReturn(owner.id(), bike.rentalId()));
        inventory.delist(owner.id(), 2);
        assertThrows(IllegalStateException.class, () -> inventory.relist(owner.id(), 2));
        service.confirmReturn(owner.id(), helmet.rentalId());
        assertEquals("unlisted", scalar("SELECT status FROM listed_items WHERE item_id=2"));
        assertTrue(logText.toString().contains("return.confirmed  | rental_id=1 item_id=1 owner_id=" + owner.id()));
    }

    @Test void onlyTheOwnerCanConfirmAReturn() throws Exception {
        service.rent(renter.id(), 1, 1);
        assertThrows(AccessDeniedException.class, () -> service.confirmReturn(renter.id(), 1));
        assertEquals("active", scalar("SELECT status FROM rentals"));
        assertEquals("rented", scalar("SELECT status FROM listed_items"));
        assertThrows(RecordNotFoundException.class, () -> service.confirmReturn(owner.id(), 99));
    }

    @Test void usernameLookup() {
        assertEquals("owner", service.username(owner.id()));
        assertThrows(RecordNotFoundException.class, () -> service.username(999));
    }

    @Test void rollsBackBothWorkflows() throws Exception {
        try (var statement = db.createStatement()) {
            String trigger = "CREATE TRIGGER block BEFORE UPDATE ON listed_items BEGIN SELECT RAISE(ABORT,'stop'); END";
            statement.execute(trigger);
            assertThrows(RepositoryException.class, () -> service.rent(renter.id(), 1, 1));
            assertEquals("0", scalar("SELECT count(*) FROM rentals"));
            statement.execute("DROP TRIGGER block");
            service.rent(renter.id(), 1, 1);
            statement.execute(trigger);
            assertThrows(RepositoryException.class, () -> service.confirmReturn(owner.id(), 1));
            assertEquals("active", scalar("SELECT status FROM rentals WHERE returned_at IS NULL"));
            assertEquals("rented", scalar("SELECT status FROM listed_items"));
        }
    }
}
