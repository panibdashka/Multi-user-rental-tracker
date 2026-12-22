package dev.rentaltracker.infrastructure;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BcryptPasswordHasherTest {
    private final BcryptPasswordHasher hasher = new BcryptPasswordHasher(4);

    @Test void hashesWithSaltAndVerifies() {
        String hash = hasher.hash("pw");
        assertTrue(hash.startsWith("$2b$04$"), hash);
        assertNotEquals(hash, hasher.hash("pw"));
        assertTrue(hasher.matches("pw", hash));
        assertFalse(hasher.matches("PW", hash));
    }

    @Test void verifiesHashesMadeWithAnotherCost() {
        assertTrue(hasher.matches("pw", new BcryptPasswordHasher(5).hash("pw")));
        assertTrue(new BcryptPasswordHasher().hash("pw").startsWith("$2b$12$"));
    }

    @Test void missingOrMalformedHashNeverMatches() {
        assertFalse(hasher.matches("pw", null));
        assertFalse(hasher.matches("pw", "not-a-hash"));
    }
}
