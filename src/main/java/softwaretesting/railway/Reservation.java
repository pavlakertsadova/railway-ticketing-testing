package softwaretesting.railway;

import java.math.BigDecimal;

/**
 * A booked trip of a customer.
 *
 * @param price what the customer has paid
 * @param discount the promotion and coupon amount in EUR, kept when the reservation changes
 */
public record Reservation(
        String reference,
        String customerEmail,
        TravelPlan plan,
        BookingChannel channel,
        BigDecimal price,
        BigDecimal discount,
        ReservationStatus status) {

    Reservation changedTo(TravelPlan newPlan, BigDecimal newPrice) {
        return new Reservation(reference, customerEmail, newPlan, channel, newPrice, discount, status);
    }

    Reservation cancelled() {
        return new Reservation(reference, customerEmail, plan, channel, price, discount, ReservationStatus.CANCELLED);
    }
}
