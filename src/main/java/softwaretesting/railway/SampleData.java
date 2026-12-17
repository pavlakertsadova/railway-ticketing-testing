package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

/** Demo data for the GUI, relative to the current date. */
public final class SampleData {

    public static final String MARIA = "maria@example.com";
    public static final String GEORGI = "georgi@example.com";

    private SampleData() {}

    public static RailwayServices services(Clock clock) {
        RailwayServices services = RailwayServices.create(clock, SampleTimetable.trains(), SampleTimetable.freeSeats());
        LocalDate today = LocalDate.now(clock);

        services.customers().register(new CustomerProfile(
                MARIA, "Maria Ivanova", "+359 888 000 111", today.minusYears(34), Language.ENGLISH, RailCard.NONE));
        services.customers().register(new CustomerProfile(
                GEORGI, "Georgi Petrov", "+359 888 000 222", today.minusYears(67), Language.GERMAN, RailCard.OVER_60S));

        services.discounts().addPromotion(Promotion.of(
                "Senior autumn offer", "10", today.minusDays(7), today.plusDays(30), 100, Set.of(PassengerType.SENIOR)));
        services.discounts().addPromotion(Promotion.of(
                "Kids travel", "15", today.minusDays(7), today.plusDays(30), 100, Set.of(PassengerType.CHILD)));
        services.discounts().addCoupon(new Coupon("WELCOME5", new BigDecimal("5.00"), today.plusDays(30), false));

        Train toPlovdiv = train("IC103");
        Train toBurgas = train("IC203");
        services.reservations().create(
                MARIA,
                TravelPlan.oneWay(BookingRequest.oneWay(toPlovdiv, RailCard.NONE, false), today.plusDays(3)),
                BookingChannel.WEB,
                null);
        services.reservations().create(
                MARIA,
                TravelPlan.oneWay(BookingRequest.oneWay(toBurgas, RailCard.NONE, false), today.plusDays(5)),
                BookingChannel.TICKET_OFFICE,
                null);
        String cancelled = services.reservations().reservationsOf(MARIA).get(1).reference();
        services.reservations().cancel(MARIA, cancelled);
        return services;
    }

    private static Train train(String number) {
        return SampleTimetable.trains().stream()
                .filter(train -> train.number().equals(number))
                .findFirst()
                .orElseThrow();
    }
}
