package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TrainSearch.returnTrains")
class TrainSearchReturnTest {

    @Test
    @DisplayName("Only trains from the outbound destination back to its origin, earliest first")
    void returnTrains() {
        Train out = TestTrains.train("OUT", "Sofia", "Plovdiv", "08:00");
        Train late = TestTrains.train("LATE", "Plovdiv", "Sofia", "18:00");
        Train early = TestTrains.train("EARLY", "Plovdiv", "Sofia", "09:00");
        Train otherStation = TestTrains.train("OTHER", "Burgas", "Sofia", "10:00");
        TrainSearch search = new TrainSearch(List.of(out, late, otherStation, early));

        assertEquals(List.of(early, late), search.returnTrains(out));
        assertEquals(List.of(out), search.trainsBetween("Sofia", "Plovdiv"));
    }
}
