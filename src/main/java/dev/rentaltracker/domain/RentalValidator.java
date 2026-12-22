package dev.rentaltracker.domain;

import java.util.Optional;

/** Rules for a new rental: duration, and that the item exists and is someone else's. */
public final class RentalValidator {
    private RentalValidator() {}

    /** Turns typed text into a day count; the range is checked by {@link #validate}. */
    public static int parseDays(String text) {
        try {
            return Integer.parseInt(text == null ? "" : text.strip());
        } catch (NumberFormatException e) {
            throw new ValidationException("Rental", "duration", "not_a_number",
                    "rental duration must be a whole number of days");
        }
    }

    /** @return the item being rented */
    public static Item validate(long renterId, Optional<Item> item, int days) {
        if (days < 1) {
            throw new ValidationException("Rental", "duration", days == 0 ? "zero" : "negative",
                    "rental duration must be at least 1 day");
        }
        Item found = item.orElseThrow(() -> new ValidationException("Rental", "item_id", "not_found",
                "that item doesn't exist anymore"));
        if (found.ownerId() == renterId) {
            throw new ValidationException("Rental", "item_id", "own_item", "you can't rent your own item");
        }
        return found;
    }
}
