// OWNER: CLI developer (Transport)
// GITLAB ISSUE(S): Implement reusable list pagination
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.transport;

import java.util.List;

public final class Pagination {
    public static final int PAGE_SIZE = 5;

    public <T> List<T> page(List<T> items, int pageIndex) {
        // TODO: Return up to 5 entries. Define pageIndex convention (0-based).
        // Render Next / Previous only if that page exists.
        throw new UnsupportedOperationException("TODO: Implement pagination");
    }
}
