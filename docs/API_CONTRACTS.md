# Cross-layer contracts

* The first write reserves SQLite's writer lock and checks for user 1 again. User 1 is always the owner in databases created by the app. No account deletion, authentication or role management is supported. Names are stripped, case-sensitive and unique. Passwords remain null.
* The CLI passes the current owner ID to services. Item lookup verifies ownership, including when closing a rental. Repositories return Optional for missing lookups and throw RecordNotFoundException for failed updates.
* A positive daily price is a whole unit in signed 64-bit range. The API retains BigDecimal and converts exactly. No rounding or exchange rate applies.
* Timestamps use UTC. Rental timestamps have a fixed-width fractional part and the due date is start plus the requested number of days. The last supported due year is 9999.
* ItemStateMachine checks the current listing status and actual active rental independently. Delisting keeps the loan open. An unlisted item cannot be relisted until returned. Returning it leaves it unlisted.
* Transactions.write scopes all related JDBC calls to the application connection. BEGIN IMMEDIATE serializes writers. A partial unique index guards against duplicate active loans. Database errors preserve their cause and expose constraint categories to callers.
* Page indices are zero-based internally. The CLI numbers entries from one across pages of five. Items sort by ID, active loans by due date then ID, history by descending rental ID. The existing pagination component works on a list in memory, suitable for a personal inventory.
* Reopening a database creates missing tables and the unique index. SQLite does not retrofit new CHECK constraints to existing tables. Back up older files and resolve any pre-existing duplicate active rentals before use.
