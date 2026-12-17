package dev.rentaltracker.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Item(long itemId, long ownerId, String itemName, String description,
                   BigDecimal costPerDay, ItemStatus status, LocalDateTime createdAt) {
    public Item {
        if (itemId <= 0 || ownerId <= 0) throw new IllegalArgumentException("Invalid item or owner ID");
        itemName = User.validName(itemName);
        costPerDay = BigDecimal.valueOf(price(costPerDay));
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
    }

    public static long price(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0
                || amount.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Enter a positive whole daily price within 64-bit range");
        }
        return amount.longValueExact();
    }
}
