package softwaretesting.railway;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Searches the timetable by destination and departure time (FR-1.1). */
public class TrainSearch {

    private final List<Train> timetable;

    public TrainSearch(List<Train> timetable) {
        this.timetable = List.copyOf(timetable);
    }

    /** Returns the trains to {@code destination} departing at or later than {@code earliestDeparture}, earliest first. */
    public List<Train> search(String destination, LocalTime earliestDeparture) {
        Objects.requireNonNull(earliestDeparture, "earliestDeparture");
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Destination is required");
        }
        List<Train> result = new ArrayList<>();
        for (Train train : timetable) {
            if (train.destination().equalsIgnoreCase(destination)
                    && !train.departure().isBefore(earliestDeparture)) {
                result.add(train);
            }
        }
        result.sort(Comparator.comparing(Train::departure));
        return result;
    }

    /** Returns the trains that go back from the destination of {@code outbound} to its origin, earliest first. */
    public List<Train> returnTrains(Train outbound) {
        return trainsBetween(outbound.destination(), outbound.origin());
    }

    /** Returns all trains from {@code origin} to {@code destination}, earliest first. */
    public List<Train> trainsBetween(String origin, String destination) {
        return search(destination, LocalTime.MIN).stream()
                .filter(train -> train.origin().equals(origin))
                .toList();
    }

    public List<String> destinations() {
        return timetable.stream().map(Train::destination).distinct().sorted().toList();
    }
}
