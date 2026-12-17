package softwaretesting.railway;

import java.time.LocalTime;

/** Test data builders for trains. All trains are 200 km long, so the base fare is 20.00 EUR. */
final class TestTrains {

    static final int DISTANCE_KM = 200;

    private TestTrains() {}

    static Train train(String number, String from, String to, String departure) {
        return new Train(number, from, to, LocalTime.parse(departure), DISTANCE_KM);
    }

    static Train sofiaToPlovdiv(String departure) {
        return train("SP-" + departure, "Sofia", "Plovdiv", departure);
    }

    static Train plovdivToSofia(String departure) {
        return train("PS-" + departure, "Plovdiv", "Sofia", departure);
    }
}
