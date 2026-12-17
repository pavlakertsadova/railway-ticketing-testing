package softwaretesting.railway;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** Demo data for the GUI. */
public final class SampleTimetable {

    private SampleTimetable() {}

    public static List<Train> trains() {
        return List.of(
                train("IC101", "Sofia", "Plovdiv", 7, 10, 156),
                train("IC103", "Sofia", "Plovdiv", 12, 0, 156),
                train("R105", "Sofia", "Plovdiv", 17, 30, 156),
                train("IC107", "Sofia", "Plovdiv", 20, 15, 156),
                train("IC201", "Sofia", "Burgas", 6, 45, 440),
                train("IC203", "Sofia", "Burgas", 14, 20, 440),
                train("IC301", "Sofia", "Varna", 9, 0, 543),
                train("IC102", "Plovdiv", "Sofia", 9, 40, 156),
                train("IC104", "Plovdiv", "Sofia", 18, 5, 156),
                train("IC202", "Burgas", "Sofia", 15, 0, 440),
                train("IC302", "Varna", "Sofia", 21, 0, 543));
    }

    /** R105 is fully booked, so the GUI can show the "no free seat" error. */
    public static Map<String, Integer> freeSeats() {
        return Map.ofEntries(
                Map.entry("IC101", 40), Map.entry("IC103", 25), Map.entry("R105", 0), Map.entry("IC107", 60),
                Map.entry("IC201", 30), Map.entry("IC203", 12), Map.entry("IC301", 50),
                Map.entry("IC102", 35), Map.entry("IC104", 20), Map.entry("IC202", 18), Map.entry("IC302", 44));
    }

    private static Train train(String number, String from, String to, int hour, int minute, int distanceKm) {
        return new Train(number, from, to, LocalTime.of(hour, minute), distanceKm);
    }
}
