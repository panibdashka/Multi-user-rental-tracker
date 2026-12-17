package dev.rentaltracker.service;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.repository.*;
import dev.rentaltracker.repository.exception.MappingException;
import java.util.Optional;

public record AccountService(UserRepository users, Transactions transactions) {
    public Optional<User> owner() { return users.findPrimaryOwner(); }

    public User loadOrCreateOwner(String usernameOnFirstLaunch) {
        return transactions.write(() -> owner().orElseGet(() -> {
            User owner = users.create(User.validName(usernameOnFirstLaunch));
            if (owner.id() != 1) throw new MappingException("Owner row is missing", null);
            return owner;
        }));
    }
}
