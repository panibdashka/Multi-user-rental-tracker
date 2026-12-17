package dev.rentaltracker.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {
    @Test void validatesIdentityAndPrices() {
        var now = LocalDateTime.now();
        assertThrows(IllegalArgumentException.class, () -> new User(0, "Sam", null, now));
        assertThrows(IllegalArgumentException.class, () -> new User(1, null, null, now));
        assertThrows(IllegalArgumentException.class, () -> new User(1, " ", null, now));
        for (BigDecimal price : new BigDecimal[]{null, BigDecimal.ZERO, new BigDecimal("0.01"), new BigDecimal("1E30")})
            assertThrows(IllegalArgumentException.class, () -> Item.price(price));
        for (int id : new int[]{0, 1}) assertThrows(IllegalArgumentException.class,
                () -> new Item(id, 0, "Tent", null, BigDecimal.ONE, ItemStatus.AVAILABLE, now));
        assertEquals(ItemStatus.AVAILABLE, ItemStatus.valueOf("AVAILABLE"));
        assertThrows(IllegalArgumentException.class, () -> RentalStatus.valueOf("LOST"));
    }

    @Test void validatesRentalTiming() {
        var now = LocalDateTime.now();
        for (long[] ids : new long[][]{{0,1,1},{1,0,1},{1,1,0}}) assertThrows(IllegalArgumentException.class,
                () -> new Rental(ids[0], ids[1], ids[2], now, now.plusDays(1), null, RentalStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> new Rental(1,1,1,now,now,null,RentalStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> new Rental(1,1,1,now,now.plusDays(1),now,RentalStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> new Rental(1,1,1,now,now.plusDays(1),null,RentalStatus.CLOSED));
        assertThrows(IllegalArgumentException.class, () -> new Rental(1,1,1,now,now.plusDays(1),now.minusDays(1),RentalStatus.CLOSED));
    }
}
