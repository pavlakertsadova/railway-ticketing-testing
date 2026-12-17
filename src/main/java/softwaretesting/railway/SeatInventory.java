package softwaretesting.railway;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Free seats per train number. Trains that are not in the map have no free seats. */
public class SeatInventory {

    private final Map<String, Integer> freeSeats;

    public SeatInventory(Map<String, Integer> freeSeats) {
        this.freeSeats = new HashMap<>(freeSeats);
    }

    public int free(Train train) {
        return freeSeats.getOrDefault(train.number(), 0);
    }

    public boolean hasFreeSeats(List<Train> trains) {
        return trains.stream().allMatch(train -> free(train) > 0);
    }

    public void take(List<Train> trains) {
        trains.forEach(train -> freeSeats.merge(train.number(), -1, Integer::sum));
    }

    public void release(List<Train> trains) {
        trains.forEach(train -> freeSeats.merge(train.number(), 1, Integer::sum));
    }
}
