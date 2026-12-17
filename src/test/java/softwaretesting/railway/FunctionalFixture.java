package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Shared set-up of the Lab 6 functional tests. "Now" is 2026-11-10 10:00. The trains are 200 km
 * long, so the base fare is 20.00 EUR.
 */
final class FunctionalFixture {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 10);
    static final LocalDate TOMORROW = TODAY.plusDays(1);
    static final String MARIA = "maria@example.com";
    static final String GEORGI = "georgi@example.com";

    static final Train RUSH = TestTrains.sofiaToPlovdiv("08:00");
    static final Train SAVER = TestTrains.sofiaToPlovdiv("12:00");
    static final Train ONE_SEAT = TestTrains.train("ONE-SEAT", "Sofia", "Plovdiv", "13:00");
    static final Train FULL = TestTrains.train("FULL", "Sofia", "Plovdiv", "14:00");
    static final Train BACK = TestTrains.plovdivToSofia("18:00");

    final MutableClock clock = new MutableClock("2026-11-10T10:00:00");
    final RailwayServices services = RailwayServices.create(
            clock,
            List.of(RUSH, SAVER, ONE_SEAT, FULL, BACK),
            Map.of(RUSH.number(), 10, SAVER.number(), 10, "ONE-SEAT", 1, "FULL", 0, BACK.number(), 10));

    FunctionalFixture() {
        registerCustomer(MARIA, 30, RailCard.NONE);
        registerCustomer(GEORGI, 70, RailCard.OVER_60S);
    }

    void registerCustomer(String email, int age, RailCard card) {
        services.customers().register(new CustomerProfile(
                email, "Name", "+359 888", TODAY.minusYears(age), Language.ENGLISH, card));
    }

    /** Price of a one-way ticket Sofia - Plovdiv (200 km) departing at {@code departure}. */
    BigDecimal price(String departure, RailCard card, boolean withChild) {
        BookingRequest request = BookingRequest.oneWay(TestTrains.sofiaToPlovdiv(departure), card, withChild);
        return services.reservations().quote(request, null).total();
    }

    PriceQuote quote(PassengerType type, String couponCode) {
        BookingRequest request = BookingRequest.oneWay(RUSH, RailCard.NONE, false).forPassenger(type);
        return services.reservations().quote(request, couponCode);
    }

    Reservation book(String email, Train train, LocalDate date) {
        TravelPlan plan = TravelPlan.oneWay(BookingRequest.oneWay(train, RailCard.NONE, false), date);
        return services.reservations().create(email, plan, BookingChannel.WEB, null);
    }

    Reservation bookRoundTrip(LocalDate date) {
        TravelPlan plan = new TravelPlan(BookingRequest.roundTrip(RUSH, BACK, RailCard.NONE, false), date, date);
        return services.reservations().create(MARIA, plan, BookingChannel.WEB, null);
    }

    static TravelPlan plan(Train train, LocalDate date) {
        return TravelPlan.oneWay(BookingRequest.oneWay(train, RailCard.NONE, false), date);
    }
}
