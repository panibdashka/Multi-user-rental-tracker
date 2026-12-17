package dev.rentaltracker;

import dev.rentaltracker.infrastructure.*;
import dev.rentaltracker.infrastructure.sqlite.*;
import dev.rentaltracker.repository.exception.RepositoryException;
import dev.rentaltracker.service.*;
import dev.rentaltracker.transport.*;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.time.Clock;
import java.util.NoSuchElementException;

public final class RentalTrackerApplication {
    private RentalTrackerApplication() {}

    public static void main(String[] args) {
        run(databasePath(args),
                new BufferedReader(new InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8)), System.out);
    }

    static Path databasePath(String[] args) {
        return Path.of(args.length == 0 ? "data/rental-tracker.db" : args[0]);
    }

    public static void run(Path file, BufferedReader reader, PrintStream out) {
        out.println("=== Rental Tracker ===");
        var input = new ConsoleInput(reader, out);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            try (var db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + file.toAbsolutePath())) {
                new DatabaseInitializer().initialize(db);
                var transactions = new SqliteTransactionManager(db);
                var users = new SqliteUserRepository(db);
                var accounts = new AccountService(users, transactions);
                var owner = accounts.owner().orElseGet(() ->
                        accounts.loadOrCreateOwner(input.readNonBlank("Owner username: ")));
                out.println("Owner: " + owner.username());
                var rentals = new SqliteRentalRepository(db);
                var inventory = new InventoryService(new SqliteItemRepository(db), rentals, transactions);
                var service = new RentalService(inventory, rentals, users, transactions, Clock.systemUTC());
                var pages = new Pagination(reader, out);
                var rentalScreen = new RentalScreen(owner.id(), input, pages, inventory, service);
                var items = new InventoryScreen(owner.id(), input, pages, inventory, rentalScreen);
                new MainMenu(reader, out, items::list, items::show,
                        rentalScreen::showRecordRental, rentalScreen::showConfirmReturn).run();
            }
        } catch (NoSuchElementException | UncheckedIOException e) {
            out.println("Input closed.");
        } catch (RepositoryException e) {
            new UserFacingErrorPresenter(out).show(e);
        } catch (SQLException | IOException e) {
            out.println("Cannot access database file.");
        }
    }
}
