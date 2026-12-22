package dev.rentaltracker.infrastructure;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.exception.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryIntegrationTest extends DatabaseTest {
    @Test void storesFiltersAndPreservesHistory() throws Exception {
        var owner = user("Alex");
        assertEquals(owner, users.findById(1).orElseThrow());
        var renter = user("O'Neil");
        assertEquals(renter, users.findByUsername("O'Neil").orElseThrow());
        var item = items.create(1, "Skis", null, BigDecimal.TEN);
        assertEquals(item, items.findById(1).orElseThrow());
        items.create(1, "Boots", "leather", BigDecimal.ONE);
        assertEquals("Boots", items.findByOwner(1, 1, 1).get(0).itemName());
        items.updateStatus(1, ItemStatus.RENTED);
        assertEquals(1, items.findByOwnerAndStatus(1, ItemStatus.AVAILABLE, 5, 0).size());
        assertEquals("Boots", items.findAvailableNotOwnedBy(2).get(0).itemName());
        assertTrue(items.findAvailableNotOwnedBy(1).isEmpty());
        var start = LocalDateTime.now();
        var rental = rentals.create(1, 2, start, start.plusDays(1));
        assertEquals(rental, rentals.findById(1).orElseThrow());
        assertEquals(rental, rentals.findActiveByItemId(1).orElseThrow());
        assertThrows(ConstraintViolationException.class, () -> rentals.create(1, 2, start, start.plusDays(2)));
        rentals.close(1, start.plusHours(3));
        assertEquals("closed", scalar("SELECT status FROM rentals"));
        assertEquals(start.plusHours(3), rentals.history(1).get(0).returnedAt());
        assertThrows(RecordNotFoundException.class, () -> rentals.close(1, start));
        assertThrows(ConstraintViolationException.class, () -> rentals.close(
                rentals.create(1, 2, start, start.plusDays(1)).rentalId(), start.minusDays(1)));
    }

    @Test void rejectsMalformedRows() throws Exception {
        user("Alex");
        items.create(1, "Skis", null, BigDecimal.ONE);
        try (var s = db.createStatement()) {
            s.execute("UPDATE users SET created_at='invalid'");
            s.execute("UPDATE listed_items SET created_at='invalid'");
        }
        assertThrows(MappingException.class, () -> users.findById(1));
        assertThrows(MappingException.class, () -> items.findById(1));
    }

    @Test void reportsClosedDatabase() throws Exception {
        db.close();
        assertThrows(RepositoryException.class, () -> users.findById(1));
        assertThrows(RepositoryException.class, () -> users.findByUsername("Alex"));
        assertThrows(RepositoryException.class, () -> items.findById(1));
        assertThrows(RepositoryException.class, () -> tx.write(() -> user("Alex")));
    }
}
