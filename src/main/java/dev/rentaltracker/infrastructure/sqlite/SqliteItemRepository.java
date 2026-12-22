package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.*;
import dev.rentaltracker.repository.ItemRepository;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public final class SqliteItemRepository extends SqliteRows<Item> implements ItemRepository {
    public SqliteItemRepository(Connection connection) { super(connection); }

    @Override Item map(ResultSet row) throws SQLException {
        return new Item(row.getLong("item_id"), row.getLong("owner_id"), row.getString("item_name"),
                row.getString("description"), row.getBigDecimal("cost_per_day"),
                ItemStatus.valueOf(row.getString("status").toUpperCase(Locale.ROOT)),
                time(row.getString("created_at")));
    }

    @Override public Optional<Item> findById(long id) {
        return query("SELECT * FROM listed_items WHERE item_id=?", id).stream().findFirst();
    }

    @Override public Item create(long owner, String name, String description, BigDecimal price) {
        return query("INSERT INTO listed_items(owner_id,item_name,description,cost_per_day,status) "
                + "VALUES(?,?,?,?,'available') RETURNING *", owner, name, description, Item.price(price)).get(0);
    }

    @Override public List<Item> findByOwner(long owner, int limit, int offset) {
        return query("SELECT * FROM listed_items WHERE owner_id=? ORDER BY item_id LIMIT ? OFFSET ?",
                owner, limit, offset);
    }

    @Override public List<Item> findAvailableNotOwnedBy(long user) {
        return query("SELECT * FROM listed_items WHERE status='available' AND owner_id<>? ORDER BY item_id", user);
    }

    @Override public List<Item> findByOwnerAndStatus(long owner, ItemStatus status, int limit, int offset) {
        return query("SELECT * FROM listed_items WHERE owner_id=? AND status=? ORDER BY item_id LIMIT ? OFFSET ?",
                owner, status.name().toLowerCase(Locale.ROOT), limit, offset);
    }

    @Override public void updateStatus(long id, ItemStatus status) {
        update("UPDATE listed_items SET status=? WHERE item_id=?", status.name().toLowerCase(Locale.ROOT), id);
    }
}
