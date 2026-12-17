package dev.rentaltracker.infrastructure;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.repository.exception.ConstraintViolationException;
import static dev.rentaltracker.repository.exception.ConstraintViolationException.ConstraintType.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DatabaseConstraintTest extends DatabaseTest {
    @Test void usernameUnique() {
        users.create("owner");
        assertEquals(UNIQUE, assertThrows(ConstraintViolationException.class, () -> users.create("owner")).getType());
    }

    @Test void rentalNeedsAnItem() {
        var now = LocalDateTime.now();
        users.create("owner");
        assertEquals(FOREIGN_KEY, assertThrows(ConstraintViolationException.class,
                () -> rentals.create(99, 1, now, now.plusDays(1))).getType());
    }

    @Test void nameRequired() {
        users.create("owner");
        assertEquals(NOT_NULL, assertThrows(ConstraintViolationException.class,
                () -> items.create(1, null, null, BigDecimal.ONE)).getType());
    }

    @Test void statusesChecked() throws Exception {
        users.create("owner");
        items.create(1, "Tent", null, BigDecimal.ONE);
        try (var s = db.createStatement()) {
            for (String sql : new String[]{"UPDATE listed_items SET status='sold'",
                    "INSERT INTO rentals(item_id,renter_id,end_time,status) VALUES(1,1,'2099-01-01','lost')"}) {
                var error = assertThrows(java.sql.SQLException.class, () -> s.executeUpdate(sql));
                var typed = new SqliteExceptionTranslator().translate(error, "status");
                assertEquals(CHECK, assertInstanceOf(ConstraintViolationException.class, typed).getType());
            }
        }
    }
}
