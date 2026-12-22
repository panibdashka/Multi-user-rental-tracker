package dev.rentaltracker.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public record User(long id, String username, String password, LocalDateTime createdAt) {
    public User {
        if (id <= 0) throw new IllegalArgumentException("Invalid user ID");
        username = validName(username);
        Objects.requireNonNull(createdAt);
    }

    public static String validName(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Name is required");
        return value.strip();
    }

    // The record's default toString would print the password hash.
    @Override public String toString() { return "User[id=" + id + ", username=" + username + "]"; }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
