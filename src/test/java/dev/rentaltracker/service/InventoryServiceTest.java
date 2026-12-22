package dev.rentaltracker.service;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.exception.RecordNotFoundException;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class InventoryServiceTest extends DatabaseTest {
    InventoryService inventory;
    User owner;
    User other;

    @BeforeEach void prepare() {
        owner = user("owner");
        other = user("other");
        inventory = new InventoryService(items, rentals, tx, log);
    }

    @Test void listedItemBelongsToTheSessionUserAndStartsAvailable() throws Exception {
        var item = inventory.listItem(owner.id(), " Tent ", "4-person", BigDecimal.TEN);
        assertEquals(String.valueOf(owner.id()), scalar("SELECT owner_id FROM listed_items WHERE item_id=" + item.itemId()));
        assertEquals("Tent", scalar("SELECT item_name FROM listed_items"));
        assertEquals("available", scalar("SELECT status FROM listed_items"));
        assertTrue(logText.toString().contains("item.listed       | item_id=1 owner_id=" + owner.id()));
    }

    @Test void invalidListingNeverReachesTheDatabase() throws Exception {
        assertThrows(ValidationException.class, () -> inventory.listItem(owner.id(), " ", null, BigDecimal.ONE));
        assertThrows(ValidationException.class, () -> inventory.listItem(owner.id(), "Tent", null, new BigDecimal("-1")));
        assertEquals("0", scalar("SELECT count(*) FROM listed_items"));
    }

    @Test void pagesAndListingsExcludeOwnItems() {
        for (int i = 0; i < 6; i++) inventory.listItem(owner.id(), "Ski " + i, "", BigDecimal.ONE);
        inventory.listItem(other.id(), "Boat", "", BigDecimal.ONE);
        assertEquals(5, inventory.listInventory(owner.id(), 0).size());
        assertEquals(6, inventory.listInventory(owner.id(), 1).get(0).itemId());
        assertThrows(IllegalArgumentException.class, () -> inventory.listInventory(owner.id(), -1));
        assertThrows(IllegalArgumentException.class, () -> inventory.listInventory(owner.id(), Integer.MAX_VALUE));
        assertEquals(java.util.List.of("Boat"), inventory.listings(owner.id()).stream().map(Item::itemName).toList());
        assertEquals(6, inventory.listings(other.id()).size());
    }

    @Test void ownerCanDelistAndRelist() throws Exception {
        inventory.listItem(owner.id(), "Tent", "", BigDecimal.ONE);
        inventory.delist(owner.id(), 1);
        assertEquals("unlisted", scalar("SELECT status FROM listed_items"));
        inventory.relist(owner.id(), 1);
        assertEquals("available", scalar("SELECT status FROM listed_items"));
    }

    @Test void nonOwnerCannotDelistRelistOrReadHistory() throws Exception {
        inventory.listItem(owner.id(), "Tent", "", BigDecimal.ONE);
        var error = assertThrows(AccessDeniedException.class, () -> inventory.delist(other.id(), 1));
        assertEquals("not_owner", error.reason());
        assertEquals("available", scalar("SELECT status FROM listed_items"));
        inventory.delist(owner.id(), 1);
        assertThrows(AccessDeniedException.class, () -> inventory.relist(other.id(), 1));
        assertEquals("unlisted", scalar("SELECT status FROM listed_items"));
        assertThrows(AccessDeniedException.class, () -> inventory.history(other.id(), 1));
        assertTrue(inventory.history(owner.id(), 1).isEmpty());
    }

    @Test void missingItemIsNotFound() {
        assertThrows(RecordNotFoundException.class, () -> inventory.owned(owner.id(), 99));
        assertThrows(RecordNotFoundException.class, () -> inventory.delist(owner.id(), 99));
    }
}
