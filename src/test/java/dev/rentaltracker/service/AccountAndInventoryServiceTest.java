package dev.rentaltracker.service;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.domain.ItemStatus;
import dev.rentaltracker.repository.exception.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountAndInventoryServiceTest extends DatabaseTest {
    @Test void initializesAndReopens() throws Exception {
        var owner = new AccountService(users, tx).loadOrCreateOwner(" Alex ");
        assertNull(owner.password());
        close();
        open();
        assertEquals(owner, new AccountService(users, tx).loadOrCreateOwner(null));
        assertEquals("1", scalar("SELECT count(*) FROM users"));
        var inventory = new InventoryService(items, rentals, tx);
        for (int i = 0; i < 6; i++) {
            assertEquals(ItemStatus.AVAILABLE, inventory.listItem(1, "Ski " + i, "", BigDecimal.ONE).status());
        }
        assertEquals(5, inventory.listInventory(1, 0).size());
        assertEquals(6, inventory.listInventory(1, 1).get(0).itemId());
        assertThrows(IllegalArgumentException.class, () -> inventory.listInventory(1, -1));
        assertThrows(IllegalArgumentException.class, () -> inventory.listInventory(1, Integer.MAX_VALUE));
        assertThrows(RecordNotFoundException.class, () -> inventory.delist(2, 1));
        assertThrows(RecordNotFoundException.class, () -> inventory.detail(1, 99));
    }

    @Test void missingOwnerDoesNotPromoteRenter() throws Exception {
        try (var s = db.createStatement()) { s.execute("INSERT INTO users(id,username) VALUES(2,'guest')"); }
        assertThrows(MappingException.class, () -> new AccountService(users, tx).loadOrCreateOwner("new"));
        assertEquals("1", scalar("SELECT count(*) FROM users"));
    }
}
