package dev.rentaltracker.domain;

import java.math.BigDecimal;

/** Rules for a new listing. */
public final class ItemValidator {
    private ItemValidator() {}

    /** Turns typed text into a cost; the range is checked by {@link #validate}. */
    public static BigDecimal parseCost(String text) {
        if (text == null || text.isBlank()) throw new ValidationException("Item", "cost", "blank", "cost per day is required");
        try {
            return new BigDecimal(text.strip());
        } catch (NumberFormatException e) {
            throw new ValidationException("Item", "cost", "not_a_number", "cost per day must be a number");
        }
    }

    /** @return the stripped item name */
    public static String validate(String name, BigDecimal costPerDay) {
        String stripped = ValidationException.required("Item", "item_name", name);
        if (costPerDay == null) throw new ValidationException("Item", "cost", "blank", "cost per day is required");
        if (costPerDay.signum() < 0) {
            throw new ValidationException("Item", "cost", "negative", "cost per day can't be negative");
        }
        try {
            Item.price(costPerDay);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Item", "cost", "out_of_range",
                    "cost per day must be a whole number of at least 1");
        }
        return stripped;
    }
}
