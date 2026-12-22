package dev.rentaltracker.service;

public interface PasswordHasher {
    String hash(String password);

    /** False for a wrong password and for a missing or malformed stored hash. */
    boolean matches(String password, String storedHash);
}
