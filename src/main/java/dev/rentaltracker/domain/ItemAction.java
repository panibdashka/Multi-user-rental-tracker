// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement domain models and item state machine
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.domain;

/** Domain actions; revise after the team agrees on the state-machine contract. */
public enum ItemAction {
    RENT, DELIST, RELIST, RETURN
}
