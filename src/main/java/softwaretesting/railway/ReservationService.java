package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Creates, shows, changes and cancels the reservations of a customer (FR-4.1 to FR-4.7). */
public class ReservationService {

    static final int REFUND_DAYS = 14;
    private static final BigDecimal ZERO_PRICE = new BigDecimal("0.00");

    private final CustomerService customers;
    private final DiscountService discounts;
    private final PriceCalculator calculator;
    private final BookingService bookingService;
    private final Clock clock;
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();

    public ReservationService(
            CustomerService customers,
            DiscountService discounts,
            PriceCalculator calculator,
            BookingService bookingService,
            Clock clock) {
        this.customers = customers;
        this.discounts = discounts;
        this.calculator = calculator;
        this.bookingService = bookingService;
        this.clock = clock;
    }

    /** The price before booking: trip price, promotion and coupon. */
    public PriceQuote quote(BookingRequest request, String couponCode) {
        return discounts.quote(calculator.tripPrice(request), request.passengerType(), couponCode);
    }

    public Reservation create(String customerEmail, TravelPlan plan, BookingChannel channel, String couponCode) {
        requireHeldRailCard(customerEmail, plan.request());
        requireFutureDeparture(plan);
        PriceQuote quote = quote(plan.request(), couponCode);
        Booking booking = bookingService.book(plan.request(), quote.total());
        discounts.redeem(quote);
        Reservation reservation = new Reservation(
                booking.reference(), customerEmail, plan, channel, quote.total(), quote.discount(),
                ReservationStatus.ACTIVE);
        reservations.put(reservation.reference(), reservation);
        return reservation;
    }

    /** All reservations of the customer from every booking channel, earliest departure first. */
    public List<Reservation> reservationsOf(String customerEmail) {
        return reservations.values().stream()
                .filter(reservation -> reservation.customerEmail().equals(customerEmail))
                .sorted(Comparator.comparing(reservation -> reservation.plan().firstDeparture()))
                .toList();
    }

    /** Reservations that are cancelled or whose last train has departed. */
    public List<Reservation> previous(String customerEmail) {
        return reservationsOf(customerEmail).stream().filter(this::isPrevious).toList();
    }

    public List<Reservation> upcoming(String customerEmail) {
        return reservationsOf(customerEmail).stream().filter(reservation -> !isPrevious(reservation)).toList();
    }

    /** FR-4.2, FR-4.4, FR-4.7: only an active reservation whose first train has not departed can change. */
    public boolean canChange(Reservation reservation) {
        return reservation.status() == ReservationStatus.ACTIVE
                && reservation.plan().firstDeparture().isAfter(now());
    }

    public ReservationChange change(String customerEmail, String reference, TravelPlan newPlan) {
        Reservation current = find(customerEmail, reference);
        requireChangeable(current);
        requireHeldRailCard(customerEmail, newPlan.request());
        requireFutureDeparture(newPlan);
        BigDecimal newPrice = calculator.tripPrice(newPlan.request()).subtract(current.discount()).max(ZERO_PRICE);
        bookingService.changeSeats(current.plan().request(), newPlan.request());
        Reservation changed = current.changedTo(newPlan, newPrice);
        reservations.put(reference, changed);
        return new ReservationChange(changed, newPrice.subtract(current.price()));
    }

    public Cancellation cancel(String customerEmail, String reference) {
        Reservation current = find(customerEmail, reference);
        requireChangeable(current);
        bookingService.releaseSeats(current.plan().request());
        Reservation cancelled = current.cancelled();
        reservations.put(reference, cancelled);
        return new Cancellation(cancelled, cancelled.price(), LocalDate.now(clock).plusDays(REFUND_DAYS));
    }

    /** NFR-9: a customer only reaches the reservations of that customer. */
    private Reservation find(String customerEmail, String reference) {
        Reservation reservation = reservations.get(reference);
        if (reservation == null || !reservation.customerEmail().equals(customerEmail)) {
            throw new BookingException("Reservation not found");
        }
        return reservation;
    }

    private boolean isPrevious(Reservation reservation) {
        return reservation.status() == ReservationStatus.CANCELLED
                || !reservation.plan().lastDeparture().isAfter(now());
    }

    private void requireChangeable(Reservation reservation) {
        if (reservation.status() == ReservationStatus.CANCELLED) {
            throw new BookingException("The reservation is cancelled");
        }
        if (!canChange(reservation)) {
            throw new BookingException("The train has already departed");
        }
    }

    /** The rail card discount only goes to a customer who holds that card (FR-2.4, FR-2.5, FR-5.6). */
    private void requireHeldRailCard(String customerEmail, BookingRequest request) {
        RailCard held = customers.view(customerEmail).railCard();
        if (request.railCard() != RailCard.NONE && request.railCard() != held) {
            throw new BookingException("The customer does not hold this rail card");
        }
    }

    private void requireFutureDeparture(TravelPlan plan) {
        if (!plan.firstDeparture().isAfter(now())) {
            throw new BookingException("The selected train has already departed");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
