// OWNER: CLI developer (Transport)
// GITLAB ISSUE(S): Add CLI input validation and tests
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.transport;

public final class ConsoleInput {
    public String readNonBlank(String prompt) {
        // TODO: Read user input safely and allow graceful EOF handling.
        throw new UnsupportedOperationException("TODO: readNonBlank");
    }

    public int readPositiveInt(String prompt) {
        // TODO: Handle invalid numbers without crashing the menu loop.
        throw new UnsupportedOperationException("TODO: readPositiveInt");
    }
}
