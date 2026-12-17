package softwaretesting.railway;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Books tickets when every train of the trip has a free seat (FR-3.3, FR-3.7, FR-3.8). */
public class BookingService {

    private static final String NO_FREE_SEAT = "No free seat on the selected train";

    private final PriceCalculator calculator;
    private final SeatInventory seats;
    private final List<Booking> bookings = new ArrayList<>();
    private int nextReferenceNumber = 1;

    /** @param freeSeats free seats per train number; trains not in the map have no free seats */
    public BookingService(PriceCalculator calculator, Map<String, Integer> freeSeats) {
        this.calculator = calculator;
        this.seats = new SeatInventory(freeSeats);
    }

    public Booking book(BookingRequest request) {
        return book(request, calculator.tripPrice(request));
    }

    /** Books the trip for a price that already includes promotions and coupons. */
    public Booking book(BookingRequest request, BigDecimal price) {
        requireFreeSeats(request.legs());
        seats.take(request.legs());
        Booking booking = new Booking(nextReference(), request, price);
        bookings.add(booking);
        return booking;
    }

    /** Gives back the seats of {@code current} and takes those of {@code changed}; on failure nothing changes. */
    public void changeSeats(BookingRequest current, BookingRequest changed) {
        seats.release(current.legs());
        if (!seats.hasFreeSeats(changed.legs())) {
            seats.take(current.legs());
            throw new BookingException(NO_FREE_SEAT);
        }
        seats.take(changed.legs());
    }

    public void releaseSeats(BookingRequest request) {
        seats.release(request.legs());
    }

    public int freeSeats(Train train) {
        return seats.free(train);
    }

    public List<Booking> bookings() {
        return List.copyOf(bookings);
    }

    private void requireFreeSeats(List<Train> trains) {
        if (!seats.hasFreeSeats(trains)) {
            throw new BookingException(NO_FREE_SEAT);
        }
    }

    private String nextReference() {
        return String.format("RT-%06d", nextReferenceNumber++);
    }
}
