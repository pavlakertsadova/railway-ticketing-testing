package softwaretesting.railway;

import java.time.Clock;
import java.util.List;
import java.util.Map;

/** All services of the portal, connected to each other. */
public record RailwayServices(
        TrainSearch trainSearch,
        PriceCalculator calculator,
        BookingService bookings,
        CustomerService customers,
        DiscountService discounts,
        ReservationService reservations) {

    public static RailwayServices create(Clock clock, List<Train> timetable, Map<String, Integer> freeSeats) {
        PriceCalculator calculator = new PriceCalculator();
        BookingService bookings = new BookingService(calculator, freeSeats);
        CustomerService customers = new CustomerService(clock);
        DiscountService discounts = new DiscountService(clock);
        ReservationService reservations = new ReservationService(customers, discounts, calculator, bookings, clock);
        return new RailwayServices(new TrainSearch(timetable), calculator, bookings, customers, discounts, reservations);
    }
}
