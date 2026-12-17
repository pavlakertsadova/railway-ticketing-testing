package softwaretesting.railway;

import java.math.BigDecimal;

/** A confirmed booking with its unique reference (FR-3.3, FR-3.10). */
public record Booking(String reference, BookingRequest request, BigDecimal price) {}
