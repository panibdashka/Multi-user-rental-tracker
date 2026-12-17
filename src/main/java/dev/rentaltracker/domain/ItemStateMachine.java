package dev.rentaltracker.domain;

import static dev.rentaltracker.domain.ItemStatus.*;

public final class ItemStateMachine {
    public ItemStatus transition(ItemStatus current, ItemAction action, boolean active) {
        boolean allowed = switch (action) {
            case RENT -> current == AVAILABLE && !active;
            case DELIST -> current == AVAILABLE && !active || current == RENTED && active;
            case RELIST -> current == UNLISTED && !active;
            case RETURN -> active && (current == RENTED || current == UNLISTED);
        };
        if (!allowed) throw new IllegalStateException("Cannot " + action + " an item with status " + current
                + " (active rental = " + active + ")");
        return switch (action) {
            case RENT -> RENTED;
            case DELIST -> UNLISTED;
            case RELIST -> AVAILABLE;
            case RETURN -> current == UNLISTED ? UNLISTED : AVAILABLE;
        };
    }
}
