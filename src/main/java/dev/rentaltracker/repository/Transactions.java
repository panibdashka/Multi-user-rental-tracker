package dev.rentaltracker.repository;

import java.util.function.Supplier;

public interface Transactions {
    <T> T write(Supplier<T> operation);
}
