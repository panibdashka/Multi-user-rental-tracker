package dev.rentaltracker.infrastructure;

import com.password4j.BcryptFunction;
import com.password4j.Password;
import com.password4j.types.Bcrypt;
import dev.rentaltracker.service.PasswordHasher;

/** bcrypt through Password4j. The salt and cost are stored inside the hash itself. */
public final class BcryptPasswordHasher implements PasswordHasher {
    public static final int DEFAULT_COST = 12;
    private final BcryptFunction bcrypt;

    public BcryptPasswordHasher() { this(DEFAULT_COST); }

    /** Tests use a low cost to stay fast. */
    public BcryptPasswordHasher(int cost) { bcrypt = BcryptFunction.getInstance(Bcrypt.B, cost); }

    @Override public String hash(String password) {
        return Password.hash(password).with(bcrypt).getResult();
    }

    @Override public boolean matches(String password, String storedHash) {
        if (storedHash == null) return false;
        try {
            // Read the cost from the stored hash, so raising DEFAULT_COST never locks out old accounts.
            return Password.check(password, storedHash).with(BcryptFunction.getInstanceFromHash(storedHash));
        } catch (RuntimeException malformed) {
            return false;
        }
    }
}
