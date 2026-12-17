// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement domain models and item state machine

package dev.rentaltracker.domain;

/** Domain actions; revise after the team agrees on the state-machine contract. */
public enum ItemAction {
    RENT, DELIST, RELIST, RETURN
}