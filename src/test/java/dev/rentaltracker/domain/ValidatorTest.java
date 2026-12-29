package dev.rentaltracker.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    private static final Item OWNED_BY_1 = new Item(7, 1, "Drill", null, BigDecimal.TEN, ItemStatus.AVAILABLE,
            LocalDateTime.now());

    private static String reason(org.junit.jupiter.api.function.Executable call) {
        return assertThrows(ValidationException.class, call).reason();
    }

    @Test void userAcceptsNormalCase() {
        assertEquals(" siim ", UserValidator.username(" siim ")); // deliberately wrong: demo of a red pipeline
        assertDoesNotThrow(() -> UserValidator.password("pw"));
    }

    @ParameterizedTest @NullSource @ValueSource(strings = {"", "  ", "\t"})
    void userRejectsBlank(String value) {
        assertEquals("blank", reason(() -> UserValidator.username(value)));
        assertEquals("blank", reason(() -> UserValidator.password(value)));
    }

    @Test void itemAcceptsNormalCase() {
        assertEquals("Drill", ItemValidator.validate(" Drill ", BigDecimal.valueOf(4)));
        assertEquals(new BigDecimal("4"), ItemValidator.parseCost(" 4 "));
    }

    @Test void itemRejectsEachKindOfBadInput() {
        var blank = assertThrows(ValidationException.class, () -> ItemValidator.validate(" ", BigDecimal.ONE));
        assertEquals("Item", blank.entity());
        assertEquals("item_name", blank.field());
        assertEquals("item name is required", blank.getMessage());
        var negative = assertThrows(ValidationException.class, () -> ItemValidator.validate("Drill", new BigDecimal("-5")));
        assertEquals("cost", negative.field());
        assertEquals("negative", negative.reason());
        assertEquals("blank", reason(() -> ItemValidator.validate("Drill", null)));
        assertEquals("out_of_range", reason(() -> ItemValidator.validate("Drill", BigDecimal.ZERO)));
        assertEquals("out_of_range", reason(() -> ItemValidator.validate("Drill", new BigDecimal("1.5"))));
        assertEquals("not_a_number", reason(() -> ItemValidator.parseCost("ten")));
        assertEquals("blank", reason(() -> ItemValidator.parseCost(" ")));
        assertEquals("blank", reason(() -> ItemValidator.parseCost(null)));
    }

    @Test void rentalAcceptsNormalCase() {
        assertSame(OWNED_BY_1, RentalValidator.validate(2, Optional.of(OWNED_BY_1), 1));
        assertEquals(3, RentalValidator.parseDays(" 3 "));
    }

    @Test void rentalRejectsEachKindOfBadInput() {
        var zero = assertThrows(ValidationException.class, () -> RentalValidator.validate(2, Optional.of(OWNED_BY_1), 0));
        assertEquals("rental duration must be at least 1 day", zero.getMessage());
        assertEquals("zero", zero.reason());
        assertEquals("negative", reason(() -> RentalValidator.validate(2, Optional.of(OWNED_BY_1), -1)));
        assertEquals("not_found", reason(() -> RentalValidator.validate(2, Optional.empty(), 1)));
        assertEquals("own_item", reason(() -> RentalValidator.validate(1, Optional.of(OWNED_BY_1), 1)));
        assertEquals("not_a_number", reason(() -> RentalValidator.parseDays("two")));
        assertEquals("not_a_number", reason(() -> RentalValidator.parseDays(null)));
    }

    @Test void userToStringHidesPasswordHash() {
        assertFalse(new User(1, "siim", "$2b$12$secret", LocalDateTime.now()).toString().contains("secret"));
    }
}
