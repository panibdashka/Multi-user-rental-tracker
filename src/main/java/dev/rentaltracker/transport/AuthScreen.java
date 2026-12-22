package dev.rentaltracker.transport;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.service.AccountService;

/** The first screen: nothing else opens until someone logs in or registers. */
public record AuthScreen(ConsoleInput input, AccountService accounts, UserFacingErrorPresenter errors) {
    public User run() {
        while (true) {
            input.out().println();
            input.out().println("=== Rental tracker ===");
            input.out().println("Do you have an account?");
            input.out().println("1) Log in");
            input.out().println("2) Register");
            switch (input.read("> ")) {
                case "1" -> {
                    var user = errors.attempt("user.login",
                            () -> accounts.login(input.read("Username: "), input.read("Password: ")));
                    if (user.isPresent()) {
                        input.out().println("Welcome back, " + user.get().username() + "!");
                        return user.get();
                    }
                }
                case "2" -> {
                    var user = errors.attempt("user.register",
                            () -> accounts.register(input.read("Username: "), input.read("Password: ")));
                    if (user.isPresent()) {
                        input.out().println("Account created. Welcome, " + user.get().username() + "!");
                        return user.get();
                    }
                }
                default -> input.out().println("Invalid option. Enter 1 or 2.");
            }
        }
    }
}
