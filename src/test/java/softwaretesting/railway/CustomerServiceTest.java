package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("CustomerService")
class CustomerServiceTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 10);
    static final String EMAIL = "maria@example.com";

    CustomerService customers;

    @BeforeEach
    void createService() {
        customers = new CustomerService(new MutableClock("2026-11-10T10:00:00"));
    }

    static CustomerProfile profile(RailCard card) {
        return new CustomerProfile(EMAIL, "Maria", "+359 888", LocalDate.of(1990, 5, 31), Language.GERMAN, card);
    }

    static CustomerProfile bornOn(LocalDate dateOfBirth, RailCard card) {
        return new CustomerProfile(EMAIL, "Maria", "+359 888", dateOfBirth, Language.GERMAN, card);
    }

    void assertRejected(String message, Runnable action) {
        CustomerException error = assertThrows(CustomerException.class, action::run);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("Add a profile")
    class Register {

        @Test
        @DisplayName("FR-5.1, FR-5.3: a registered profile can be viewed")
        void registeredProfileCanBeViewed() {
            customers.register(profile(RailCard.NONE));

            assertEquals(profile(RailCard.NONE), customers.view(EMAIL));
            assertEquals(List.of(EMAIL), customers.emails());
        }

        @Test
        @DisplayName("FR-5.4: an e-mail address can be registered once")
        void duplicateEmail() {
            customers.register(profile(RailCard.NONE));
            CustomerProfile other =
                    new CustomerProfile(EMAIL, "Other", "1", LocalDate.of(2000, 1, 1), Language.FRENCH, RailCard.NONE);

            assertRejected("E-mail already registered", () -> customers.register(other));
            assertEquals("Maria", customers.view(EMAIL).name());
        }

        @ParameterizedTest(name = "Invalid e-mail [{0}]")
        @ValueSource(strings = {"", "maria", "maria@example", "@example.com", "ma ria@example.com", "a@b@c.com"})
        void invalidEmail(String email) {
            CustomerProfile invalid =
                    new CustomerProfile(email, "Maria", "1", LocalDate.of(1990, 1, 1), Language.GERMAN, RailCard.NONE);

            assertRejected("Invalid e-mail address", () -> customers.register(invalid));
        }

        @Test
        @DisplayName("Name and phone number are required")
        void requiredFields() {
            LocalDate born = LocalDate.of(1990, 1, 1);
            assertRejected("Name is required", () -> customers.register(
                    new CustomerProfile(EMAIL, " ", "1", born, Language.GERMAN, RailCard.NONE)));
            assertRejected("Phone number is required", () -> customers.register(
                    new CustomerProfile(EMAIL, "Maria", " ", born, Language.GERMAN, RailCard.NONE)));
        }

        @Test
        @DisplayName("FR-5.5: date of birth today is allowed, tomorrow is not")
        void dateOfBirthBoundary() {
            assertEquals(TODAY, customers.register(bornOn(TODAY, RailCard.NONE)).dateOfBirth());

            CustomerService other = new CustomerService(new MutableClock("2026-11-10T10:00:00"));
            assertRejected("Invalid date of birth", () -> other.register(bornOn(TODAY.plusDays(1), RailCard.NONE)));
        }

        @Test
        @DisplayName("FR-5.6: over 60s card from the 60th birthday, not one day earlier")
        void over60sBoundary() {
            LocalDate exactlySixty = TODAY.minusYears(60);
            assertEquals(RailCard.OVER_60S, customers.register(bornOn(exactlySixty, RailCard.OVER_60S)).railCard());

            CustomerService other = new CustomerService(new MutableClock("2026-11-10T10:00:00"));
            assertRejected("Over 60s rail card requires age 60 or older",
                    () -> other.register(bornOn(exactlySixty.plusDays(1), RailCard.OVER_60S)));
        }
    }

    @Nested
    @DisplayName("Edit a profile")
    class Update {

        @Test
        @DisplayName("FR-5.2: all fields except the e-mail address can change")
        void fieldsChange() {
            customers.register(profile(RailCard.NONE));
            CustomerProfile changed = new CustomerProfile(
                    EMAIL, "Maria P.", "+359 999", LocalDate.of(1991, 6, 1), Language.FRENCH, RailCard.FAMILY);

            customers.update(changed);

            assertEquals(changed, customers.view(EMAIL));
        }

        @Test
        @DisplayName("An unknown customer cannot be edited or viewed")
        void unknownCustomer() {
            assertRejected("Customer not found", () -> customers.update(profile(RailCard.NONE)));
            assertRejected("Customer not found", () -> customers.view(EMAIL));
        }

        @Test
        @DisplayName("Edited data is validated too")
        void editedDataIsValidated() {
            customers.register(profile(RailCard.NONE));

            assertRejected("Over 60s rail card requires age 60 or older",
                    () -> customers.update(profile(RailCard.OVER_60S)));
            assertEquals(RailCard.NONE, customers.view(EMAIL).railCard());
        }

        @Test
        @DisplayName("FR-2.9: a second rail card is rejected and the existing card stays")
        void secondRailCard() {
            customers.register(bornOn(TODAY.minusYears(70), RailCard.OVER_60S));

            assertRejected("You can only hold one type of rail card",
                    () -> customers.update(bornOn(TODAY.minusYears(70), RailCard.FAMILY)));
            assertEquals(RailCard.OVER_60S, customers.view(EMAIL).railCard());
        }

        @Test
        @DisplayName("FR-2.8: a card can be removed and then another one added")
        void removeThenAddCard() {
            customers.register(profile(RailCard.FAMILY));

            customers.update(profile(RailCard.FAMILY));
            customers.update(profile(RailCard.NONE));
            customers.update(profile(RailCard.FAMILY));

            assertEquals(RailCard.FAMILY, customers.view(EMAIL).railCard());
        }
    }
}
