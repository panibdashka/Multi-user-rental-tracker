package dev.rentaltracker;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.infrastructure.*;
import dev.rentaltracker.infrastructure.sqlite.*;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.service.*;
import dev.rentaltracker.transport.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class RentalTrackerApplication {
    private RentalTrackerApplication() {}

    public static void main(String[] args) {
        Path database = databasePath(args, System.getenv());
        run(database, logPath(database, System.getenv()),
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), System.out);
    }

    /** A command-line argument wins, then RENTAL_DB_PATH, then data/rental-tracker.db. */
    static Path databasePath(String[] args, Map<String, String> env) {
        if (args.length > 0) return Path.of(args[0]);
        return Path.of(setting(env, "RENTAL_DB_PATH").orElse("data/rental-tracker.db"));
    }

    /** RENTAL_LOG_PATH, or app.log next to the database. */
    static Path logPath(Path database, Map<String, String> env) {
        return setting(env, "RENTAL_LOG_PATH").map(Path::of)
                .orElseGet(() -> database.toAbsolutePath().getParent().resolve("app.log"));
    }

    private static Optional<String> setting(Map<String, String> env, String name) {
        return Optional.ofNullable(env.get(name)).filter(value -> !value.isBlank());
    }

    /** Writes the log to app.log next to the database. */
    public static void run(Path file, BufferedReader reader, PrintStream out) {
        run(file, logPath(file, Map.of()), reader, out);
    }

    public static void run(Path file, Path logPath, BufferedReader reader, PrintStream out) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.createDirectories(logPath.toAbsolutePath().getParent());
        } catch (IOException e) {
            out.println("Cannot access database file.");
            return;
        }
        try (var logFile = new PrintWriter(Files.newBufferedWriter(logPath,
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND), true)) {
            run(file, reader, out, new StructuredLogger(logFile, Clock.systemUTC()));
        } catch (IOException e) {
            out.println("Cannot access database file.");
        }
    }

    static void run(Path file, BufferedReader reader, PrintStream out, StructuredLogger log) {
        Connection db;
        try {
            db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + file.toAbsolutePath());
            try {
                new DatabaseInitializer().initialize(db);
            } catch (RuntimeException e) {
                closeAfterFailure(db, e);
                throw e;
            }
        } catch (SQLException | RuntimeException e) {
            // Unrecoverable: without a database there is nothing to show, so log it and exit.
            log.error("db.open", "file", file.getFileName(), "exception", e.getClass().getSimpleName(),
                    "detail", e.getMessage(), "cause", e.getCause());
            out.println("Database unavailable. The app cannot start; see app.log for details.");
            return;
        }
        log.info("db.opened", "file", file.getFileName());
        try (db) {
            session(db, reader, out, log);
        } catch (SQLException e) {
            log.error("db.close", "detail", e.getMessage());
        }
        log.info("db.closed", "file", file.getFileName());
    }

    private static void session(Connection db, BufferedReader reader, PrintStream out, StructuredLogger log) {
        var input = new ConsoleInput(reader, out);
        var errors = new UserFacingErrorPresenter(out, log);
        var transactions = new SqliteTransactionManager(db);
        var users = new SqliteUserRepository(db);
        var accounts = new AccountService(users, transactions, new BcryptPasswordHasher(), log);
        var rentals = new SqliteRentalRepository(db);
        var inventory = new InventoryService(new SqliteItemRepository(db), rentals, transactions, log);
        var service = new RentalService(inventory, rentals, users, transactions, Clock.systemUTC(), log);
        try {
            User user = new AuthScreen(input, accounts, errors).run();
            var pages = new Pagination(reader, out);
            var rentalScreen = new RentalScreen(user, input, pages, inventory, service);
            var items = new InventoryScreen(user, input, pages, inventory, rentalScreen);
            new MainMenu(reader, out, errors, items::list, items::show,
                    rentalScreen::browse, rentalScreen::showConfirmReturn).run();
            log.info("user.logout", "user_id", user.id());
        } catch (NoSuchElementException | UncheckedIOException e) {
            log.info("input.closed");
            out.println("Input closed.");
        }
    }

    private static void closeAfterFailure(Connection db, RuntimeException failure) {
        try {
            db.close();
        } catch (SQLException e) {
            failure.addSuppressed(e);
        }
    }
}
