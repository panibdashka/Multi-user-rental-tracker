package dev.rentaltracker.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public record Rental(long rentalId, long itemId, long renterId, LocalDateTime startTime,
                     LocalDateTime endTime, LocalDateTime returnedAt, RentalStatus status) {
    public Rental {
        if (rentalId <= 0 || itemId <= 0 || renterId <= 0) throw new IllegalArgumentException("Invalid rental IDs");
        Objects.requireNonNull(status);
        if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("Invalid rental interval");
        if ((status == RentalStatus.ACTIVE) != (returnedAt == null)
                || returnedAt != null && returnedAt.isBefore(startTime)) {
            throw new IllegalArgumentException("Invalid return time or status");
        }
    }
}
