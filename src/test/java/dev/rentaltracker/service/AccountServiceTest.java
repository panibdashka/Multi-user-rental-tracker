package dev.rentaltracker.service;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.domain.ValidationException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest extends DatabaseTest {
    AccountService accounts;

    @BeforeEach void prepare() { accounts = new AccountService(users, tx, hasher, log); }

    @Test void registerStoresAHashNeverThePlaintext() throws Exception {
        var user = accounts.register(" siim ", "correct horse");
        assertEquals("siim", scalar("SELECT username FROM users WHERE id=" + user.id()));
        String stored = scalar("SELECT password FROM users WHERE id=" + user.id());
        assertNotEquals("correct horse", stored);
        assertFalse(stored.contains("correct horse"));
        assertTrue(stored.startsWith("$2b$"), stored);
        assertTrue(hasher.matches("correct horse", stored));
    }

    @Test void sameHashTwiceIsNeverStored() throws Exception {
        accounts.register("a", "same");
        accounts.register("b", "same");
        assertNotEquals(scalar("SELECT password FROM users WHERE id=1"), scalar("SELECT password FROM users WHERE id=2"));
    }

    @Test void takenUsernameIsRejectedWithReadableMessage() throws Exception {
        accounts.register("siim", "pw");
        var error = assertThrows(ValidationException.class, () -> accounts.register("siim", "other"));
        assertEquals("that username is already taken", error.getMessage());
        assertEquals("taken", error.reason());
        assertEquals("1", scalar("SELECT count(*) FROM users"));
    }

    @Test void blankFieldsNeverReachTheDatabase() throws Exception {
        assertEquals("username", assertThrows(ValidationException.class, () -> accounts.register(" ", "pw")).field());
        assertEquals("password", assertThrows(ValidationException.class, () -> accounts.register("siim", "")).field());
        assertEquals("0", scalar("SELECT count(*) FROM users"));
    }

    @Test void loginWithRightPasswordSucceeds() {
        var registered = accounts.register("siim", "pw");
        assertEquals(registered.id(), accounts.login(" siim ", "pw").id());
        assertTrue(logText.toString().contains("user.login        | user_id=" + registered.id()));
    }

    @Test void loginWithWrongPasswordFails() {
        accounts.register("siim", "pw");
        var error = assertThrows(AccessDeniedException.class, () -> accounts.login("siim", "PW"));
        assertEquals("wrong_password", error.reason());
        assertEquals("wrong username or password", error.getMessage());
    }

    @Test void loginWithUnknownUsernameFailsWithTheSameMessage() {
        var error = assertThrows(AccessDeniedException.class, () -> accounts.login("nobody", "pw"));
        assertEquals("unknown_user", error.reason());
        assertEquals("wrong username or password", error.getMessage());
        assertThrows(AccessDeniedException.class, () -> accounts.login(null, "pw"));
    }

    @Test void accountWithoutStoredHashCannotLogIn() throws Exception {
        user("legacy");
        try (var s = db.createStatement()) { s.execute("UPDATE users SET password='not-a-hash'"); }
        assertThrows(AccessDeniedException.class, () -> accounts.login("legacy", "anything"));
    }
}
