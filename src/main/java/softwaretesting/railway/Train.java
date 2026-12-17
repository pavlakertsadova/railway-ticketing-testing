package softwaretesting.railway;

import java.time.LocalTime;

/** A scheduled train service between two stations. */
public record Train(String number, String origin, String destination, LocalTime departure, int distanceKm) {

    /** Shown in the train lists of the GUI. */
    @Override
    public String toString() {
        return number + " " + departure;
    }
}
