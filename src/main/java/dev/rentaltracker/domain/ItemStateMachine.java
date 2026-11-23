// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement domain models and item state machine
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.domain;

/** Validates state transitions in application code (not merely by SQL CHECK). */
public final class ItemStateMachine {
    public ItemStatus transition(ItemStatus current, ItemAction action, boolean hasActiveRental) {
        // TODO: Enforce only permitted transitions from the specification.
        // IMPORTANT: A rented item may be delisted while rental stays ACTIVE.
        // On return, a previously delisted item must remain UNLISTED.
        // Do not infer the presence of an active rental from UNLISTED alone.
        throw new UnsupportedOperationException("TODO: Implement domain state machine");
    }
}
