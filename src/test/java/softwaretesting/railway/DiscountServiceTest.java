package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("DiscountService")
class DiscountServiceTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 10);
    static final BigDecimal TRIP = new BigDecimal("20.00");

    DiscountService discounts;

    @BeforeEach
    void createService() {
        discounts = new DiscountService(new MutableClock("2026-11-10T10:00:00"));
    }

    static Promotion seniorPromotion(String name, String percent, int maxUses) {
        return Promotion.of(name, percent, TODAY.minusDays(1), TODAY.plusDays(1), maxUses, Set.of(PassengerType.SENIOR));
    }

    PriceQuote quoteFor(PassengerType type) {
        return discounts.quote(TRIP, type, null);
    }

    @Nested
    @DisplayName("Promotions")
    class Promotions {

        @Test
        @DisplayName("FR-6.1: a promotion applies only to its passenger types")
        void onlyForItsPassengerTypes() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 5));

            assertEquals(new BigDecimal("18.00"), quoteFor(PassengerType.SENIOR).total());
            assertEquals(new BigDecimal("20.00"), quoteFor(PassengerType.ADULT).total());
            assertNull(quoteFor(PassengerType.ADULT).promotionName());
        }

        @ParameterizedTest(name = "Valid {0} to {1} -> {2} EUR")
        @CsvSource({
            "2026-11-10, 2026-11-20, 18.00", // first day
            "2026-11-01, 2026-11-10, 18.00", // last day
            "2026-11-11, 2026-11-20, 20.00", // starts tomorrow
            "2026-11-01, 2026-11-09, 20.00", // FR-6.4: ended yesterday
        })
        void validityBoundaries(LocalDate from, LocalDate until, BigDecimal expected) {
            discounts.addPromotion(Promotion.of("P", "10", from, until, 5, Set.of(PassengerType.SENIOR)));

            assertEquals(expected, quoteFor(PassengerType.SENIOR).total());
        }

        @Test
        @DisplayName("FR-6.3: a deactivated promotion gives no discount")
        void deactivated() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 5));

            discounts.deactivatePromotion("Senior");

            assertEquals(new BigDecimal("20.00"), quoteFor(PassengerType.SENIOR).total());
        }

        @Test
        @DisplayName("FR-6.2: a promotion stops at its maximum number of uses")
        void maximumUses() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 2));

            discounts.redeem(quoteFor(PassengerType.SENIOR));
            assertEquals(new BigDecimal("18.00"), quoteFor(PassengerType.SENIOR).total());

            discounts.redeem(quoteFor(PassengerType.SENIOR));
            assertEquals(new BigDecimal("20.00"), quoteFor(PassengerType.SENIOR).total());
        }

        @Test
        @DisplayName("A quote alone does not count as a use")
        void quoteDoesNotCount() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 1));

            quoteFor(PassengerType.SENIOR);
            quoteFor(PassengerType.SENIOR);

            assertEquals(0, discounts.promotions().get(0).uses());
        }

        @Test
        @DisplayName("The largest promotion is applied, only one")
        void largestPromotion() {
            discounts.addPromotion(seniorPromotion("Small", "5", 5));
            discounts.addPromotion(seniorPromotion("Large", "25", 5));
            discounts.addPromotion(seniorPromotion("Medium", "10", 5));

            PriceQuote quote = quoteFor(PassengerType.SENIOR);

            assertEquals("Large", quote.promotionName());
            assertEquals(new BigDecimal("15.00"), quote.total());
        }

        @Test
        @DisplayName("The discount is rounded half-up to 0.01 EUR")
        void rounding() {
            discounts.addPromotion(seniorPromotion("Senior", "12.5", 5));

            // 0.13 * 12.5 % = 0.01625 -> 0.02
            PriceQuote quote = discounts.quote(new BigDecimal("0.13"), PassengerType.SENIOR, null);

            assertEquals(new BigDecimal("0.02"), quote.promotionDiscount());
            assertEquals(new BigDecimal("0.11"), quote.total());
        }

        @Test
        @DisplayName("Names are unique and only known promotions can be deactivated")
        void namesAreUnique() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 5));

            assertThrows(BookingException.class, () -> discounts.addPromotion(seniorPromotion("Senior", "20", 5)));
            assertThrows(BookingException.class, () -> discounts.deactivatePromotion("Unknown"));
        }

        @ParameterizedTest(name = "Invalid percent {0}")
        @ValueSource(strings = {"0", "-1", "100.01"})
        void invalidPercent(String percent) {
            assertThrows(IllegalArgumentException.class, () -> seniorPromotion("P", percent, 5));
        }

        @Test
        @DisplayName("100 percent is the highest valid discount")
        void hundredPercent() {
            discounts.addPromotion(seniorPromotion("Free", "100", 5));

            assertEquals(0, BigDecimal.ZERO.compareTo(quoteFor(PassengerType.SENIOR).total()));
        }

        @Test
        @DisplayName("Missing promotion values are rejected")
        void missingPromotionValues() {
            Set<PassengerType> senior = Set.of(PassengerType.SENIOR);
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Promotion(null, BigDecimal.ONE, TODAY, TODAY, 1, senior, 0, true)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Promotion("P", null, TODAY, TODAY, 1, senior, 0, true)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Promotion("P", BigDecimal.ONE, TODAY, TODAY, 1, null, 0, true)));
        }

        @Test
        @DisplayName("Other invalid promotions are rejected")
        void invalidPromotions() {
            Set<PassengerType> senior = Set.of(PassengerType.SENIOR);
            assertAll(
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> Promotion.of(" ", "10", TODAY, TODAY, 1, senior)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> Promotion.of("P", "10", TODAY, TODAY.minusDays(1), 1, senior)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> Promotion.of("P", "10", TODAY, TODAY, 0, senior)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> Promotion.of("P", "10", TODAY, TODAY, 1, Set.of())));
        }
    }

    @Nested
    @DisplayName("Coupons")
    class Coupons {

        void addCoupon(String value, LocalDate validUntil, boolean used) {
            discounts.addCoupon(new Coupon("SAVE", new BigDecimal(value), validUntil, used));
        }

        void assertCouponError(String message) {
            BookingException error =
                    assertThrows(BookingException.class, () -> discounts.quote(TRIP, PassengerType.ADULT, "SAVE"));
            assertEquals(message, error.getMessage());
        }

        @Test
        @DisplayName("FR-2.10: a valid coupon is deducted from the price")
        void validCoupon() {
            addCoupon("5.00", TODAY, false);

            PriceQuote quote = discounts.quote(TRIP, PassengerType.ADULT, " SAVE ");

            assertAll(
                    () -> assertEquals("SAVE", quote.couponCode()),
                    () -> assertEquals(new BigDecimal("5.00"), quote.couponDiscount()),
                    () -> assertEquals(new BigDecimal("15.00"), quote.total()));
        }

        @Test
        @DisplayName("Promotion first, then coupon")
        void promotionThenCoupon() {
            discounts.addPromotion(seniorPromotion("Senior", "10", 5));
            addCoupon("5.00", TODAY, false);

            PriceQuote quote = discounts.quote(TRIP, PassengerType.SENIOR, "SAVE");

            assertEquals(new BigDecimal("13.00"), quote.total());
            assertEquals(new BigDecimal("7.00"), quote.discount());
        }

        @Test
        @DisplayName("The total is never below zero")
        void totalNotBelowZero() {
            addCoupon("50.00", TODAY, false);

            PriceQuote quote = discounts.quote(TRIP, PassengerType.ADULT, "SAVE");

            assertEquals(new BigDecimal("0.00"), quote.total());
            assertEquals(new BigDecimal("20.00"), quote.couponDiscount());
        }

        @ParameterizedTest(name = "No coupon: [{0}]")
        @NullSource
        @ValueSource(strings = {"", "  "})
        void noCoupon(String code) {
            PriceQuote quote = discounts.quote(TRIP, PassengerType.ADULT, code);

            assertNull(quote.couponCode());
            assertEquals(TRIP, quote.total());
        }

        @Test
        @DisplayName("FR-2.11: unknown code")
        void unknownCode() {
            assertCouponError("Coupon code is unknown");
        }

        @Test
        @DisplayName("FR-2.11: expired yesterday")
        void expired() {
            addCoupon("5.00", TODAY.minusDays(1), false);

            assertCouponError("Coupon has expired");
        }

        @Test
        @DisplayName("FR-2.11: a coupon works once")
        void usedOnce() {
            addCoupon("5.00", TODAY, false);

            discounts.redeem(discounts.quote(TRIP, PassengerType.ADULT, "SAVE"));

            assertCouponError("Coupon has already been used");
            assertTrue(discounts.coupons().get(0).used());
        }

        @Test
        @DisplayName("Invalid coupons are rejected and codes are unique")
        void invalidCoupons() {
            addCoupon("5.00", TODAY, false);

            assertAll(
                    () -> assertThrows(BookingException.class, () -> addCoupon("1.00", TODAY, false)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Coupon(null, BigDecimal.ONE, TODAY, false)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Coupon("X", null, TODAY, false)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Coupon(" ", BigDecimal.ONE, TODAY, false)),
                    () -> assertThrows(IllegalArgumentException.class,
                            () -> new Coupon("X", BigDecimal.ZERO, TODAY, false)));
        }

        @Test
        @DisplayName("Redeeming a quote without discounts changes nothing")
        void redeemWithoutDiscounts() {
            discounts.redeem(discounts.quote(TRIP, PassengerType.ADULT, null));

            assertEquals(List.of(), discounts.promotions());
            assertEquals(List.of(), discounts.coupons());
        }
    }
}
