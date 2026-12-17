package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The result of cancelling a reservation (FR-4.6).
 *
 * @param refund amount in EUR that goes back to the original payment method
 * @param refundDueBy last day for the refund
 */
public record Cancellation(Reservation reservation, BigDecimal refund, LocalDate refundDueBy) {}
