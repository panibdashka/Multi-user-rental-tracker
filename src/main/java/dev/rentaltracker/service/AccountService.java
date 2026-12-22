package dev.rentaltracker.service;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.domain.UserValidator;
import dev.rentaltracker.domain.ValidationException;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.repository.*;

public record AccountService(UserRepository users, Transactions transactions, PasswordHasher hasher,
                             StructuredLogger log) {
    public User register(String username, String password) {
        String name = UserValidator.username(username);
        UserValidator.password(password);
        String hash = hasher.hash(password); // slow on purpose: keep it outside the write lock
        User user = transactions.write(() -> {
            if (users.findByUsername(name).isPresent()) {
                throw new ValidationException("User", "username", "taken", "that username is already taken");
            }
            return users.create(name, hash);
        });
        log.info("user.registered", "user_id", user.id());
        return user;
    }

    /** Same message for an unknown username and a wrong password, so neither gives away which accounts exist. */
    public User login(String username, String password) {
        String name = username == null ? "" : username.strip();
        User user = users.findByUsername(name).orElseThrow(() ->
                new AccessDeniedException("unknown_user", "wrong username or password"));
        if (!hasher.matches(password, user.password())) {
            throw new AccessDeniedException("wrong_password", "wrong username or password", "user_id", user.id());
        }
        log.info("user.login", "user_id", user.id());
        return user;
    }
}
