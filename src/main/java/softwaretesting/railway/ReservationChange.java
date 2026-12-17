package softwaretesting.railway;

import java.math.BigDecimal;

/**
 * The result of changing a reservation (FR-4.3).
 *
 * @param difference new price minus old price: positive is charged, negative is refunded
 */
public record ReservationChange(Reservation reservation, BigDecimal difference) {}
