package dev.rentaltracker.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Map;

class ItemStateMachineTest {
    @Test void checksAllCombinations() {
        var machine = new ItemStateMachine();
        var allowed = Map.of("AVAILABLE RENT false", "RENTED", "AVAILABLE DELIST false", "UNLISTED",
                "RENTED DELIST true", "UNLISTED", "RENTED RETURN true", "AVAILABLE",
                "UNLISTED RETURN true", "UNLISTED", "UNLISTED RELIST false", "AVAILABLE");
        for (var state : ItemStatus.values()) for (var action : ItemAction.values()) {
            for (boolean active : new boolean[]{true, false}) {
                var expected = allowed.get(state + " " + action + " " + active);
                if (expected == null) assertThrows(IllegalStateException.class,
                        () -> machine.transition(state, action, active));
                else assertEquals(expected, machine.transition(state, action, active).name());
            }
        }
    }
}
