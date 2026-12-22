package dev.rentaltracker.domain;

/** Rules for a new account. */
public final class UserValidator {
    private UserValidator() {}

    /** @return the stripped username */
    public static String username(String username) {
        return ValidationException.required("User", "username", username);
    }

    public static void password(String password) {
        ValidationException.required("User", "password", password);
    }
}
