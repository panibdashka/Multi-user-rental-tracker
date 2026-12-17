package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.RentalRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.*;
import java.util.*;

public final class SqliteRentalRepository extends SqliteRows<Rental> implements RentalRepository {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSSSSS");

    public SqliteRentalRepository(Connection connection) { super(connection); }

    @Override Rental map(ResultSet row) throws SQLException {
        String returned = row.getString("returned_at");
        return new Rental(row.getLong("rental_id"), row.getLong("item_id"), row.getLong("renter_id"),
                time(row.getString("start_time")), time(row.getString("end_time")),
                returned == null ? null : time(returned),
                RentalStatus.valueOf(row.getString("status").toUpperCase(Locale.ROOT)));
    }

    @Override public Rental create(long item, long renter, LocalDateTime start, LocalDateTime end) {
        return query("INSERT INTO rentals(item_id,renter_id,start_time,end_time,status) "
                + "VALUES(?,?,?,?,'active') RETURNING *", item, renter, FORMAT.format(start), FORMAT.format(end)).get(0);
    }

    @Override public Optional<Rental> findById(long id) {
        return query("SELECT * FROM rentals WHERE rental_id=?", id).stream().findFirst();
    }

    @Override public Optional<Rental> findActiveByItemId(long item) {
        return query("SELECT * FROM rentals WHERE item_id=? AND status='active'", item).stream().findFirst();
    }

    @Override public List<Rental> findActiveByOwnerSortedByDueDate(long owner) {
        return query("SELECT r.* FROM rentals r JOIN listed_items i ON i.item_id=r.item_id "
                + "WHERE i.owner_id=? AND r.status='active' ORDER BY r.end_time,r.rental_id", owner);
    }

    @Override public List<Rental> history(long item) {
        return query("SELECT * FROM rentals WHERE item_id=? ORDER BY rental_id DESC", item);
    }

    @Override public void close(long id, LocalDateTime returned) {
        update("UPDATE rentals SET status='closed',returned_at=? WHERE rental_id=? AND status='active'",
                FORMAT.format(returned), id);
    }
}
