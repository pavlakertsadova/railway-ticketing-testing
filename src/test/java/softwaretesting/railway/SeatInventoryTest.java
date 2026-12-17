package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("SeatInventory")
class SeatInventoryTest {

    static final Train FREE = TestTrains.train("FREE", "Sofia", "Plovdiv", "08:00");
    static final Train FULL = TestTrains.train("FULL", "Sofia", "Plovdiv", "08:00");
    static final Train UNKNOWN = TestTrains.train("UNKNOWN", "Sofia", "Plovdiv", "08:00");

    SeatInventory seats;

    @BeforeEach
    void createInventory() {
        seats = new SeatInventory(Map.of("FREE", 2, "FULL", 0));
    }

    @Test
    @DisplayName("Take and release change the number of free seats")
    void takeAndRelease() {
        seats.take(List.of(FREE));
        assertEquals(1, seats.free(FREE));

        seats.release(List.of(FREE));
        assertEquals(2, seats.free(FREE));
    }

    @Test
    @DisplayName("All trains need a free seat")
    void allTrainsNeedASeat() {
        assertTrue(seats.hasFreeSeats(List.of(FREE)));
        assertFalse(seats.hasFreeSeats(List.of(FREE, FULL)));
    }

    @Test
    @DisplayName("A train missing from the map has no free seats")
    void unknownTrain() {
        assertEquals(0, seats.free(UNKNOWN));
        assertFalse(seats.hasFreeSeats(List.of(UNKNOWN)));
    }
}
