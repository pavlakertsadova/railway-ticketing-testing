package softwaretesting.railway.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.RailCard;
import softwaretesting.railway.SampleData;
import softwaretesting.railway.SampleTimetable;
import softwaretesting.railway.Train;

/**
 * Lab 7: the system test cases TC-01 to TC-10 of the test plan (docs/lab07-vvt-plan.md), run
 * through the panels of the portal with the sample data, exactly as a tester would click them.
 */
@Tag("system")
@DisplayName("System test cases of the test plan")
class SystemTestCasesTest {

    PortalPanel portal;
    BookingPanel booking;
    ReservationsPanel reservations;
    ProfilePanel profile;

    @BeforeEach
    void startPortal() {
        portal = new PortalPanel(SampleData.services(Clock.systemDefaultZone()));
        booking = portal.bookingPanel;
        reservations = portal.reservationsPanel;
        profile = portal.profilePanel;
    }

    void search(String destination, String earliest) {
        booking.destination.setSelectedItem(destination);
        booking.earliestDeparture.setText(earliest);
        booking.searchButton.doClick();
    }

    List<String> shownTrains() {
        return IntStream.range(0, booking.outboundModel.getRowCount())
                .mapToObj(row -> booking.outboundModel.rowAt(row).number())
                .toList();
    }

    void selectTrain(String number) {
        booking.outboundTable.setRowSelectionInterval(shownTrains().indexOf(number), shownTrains().indexOf(number));
    }

    static Train train(String number) {
        return SampleTimetable.trains().stream().filter(t -> t.number().equals(number)).findFirst().orElseThrow();
    }

    void selectReservation(String filter) {
        reservations.show.setSelectedItem(filter);
        reservations.table.setRowSelectionInterval(0, 0);
    }

    @Test
    @DisplayName("TC-01: search trains by destination and earliest departure")
    void tc01Search() {
        search("Plovdiv", "09:00");
        assertEquals(List.of("IC103", "R105", "IC107"), shownTrains());

        search("Varna", "22:00");
        assertEquals("No trains found", booking.statusLabel.getText());

        search("Plovdiv", "9 o'clock");
        assertEquals("Enter the time as HH:mm, for example 09:30", booking.statusLabel.getText());
    }

    @Test
    @DisplayName("TC-02: one-way ticket price with the dynamic pricing rules")
    void tc02OneWayPrice() {
        search("Plovdiv", "07:00");
        selectTrain("IC101"); // 07:10, rush hour
        assertEquals("Price: 15.60 EUR", booking.priceLabel.getText());

        selectTrain("IC103"); // 12:00, saver
        assertEquals("Price: 14.82 EUR", booking.priceLabel.getText());

        booking.withChild.doClick(); // 10 % child discount
        assertEquals("Price: 13.34 EUR", booking.priceLabel.getText());

        portal.customer.setSelectedItem(SampleData.GEORGI); // over 60s card is selected
        booking.withChild.doClick();
        assertEquals("Price: 9.78 EUR", booking.priceLabel.getText());
    }

    @Test
    @DisplayName("TC-03: round trip price and return date check")
    void tc03RoundTrip() {
        portal.customer.setSelectedItem(SampleData.GEORGI);
        search("Plovdiv", "09:00");
        selectTrain("IC103");
        booking.roundTrip.doClick();
        assertEquals(2, booking.returnModel.getRowCount()); // IC102, IC104
        booking.returnTable.setRowSelectionInterval(1, 1); // IC104 18:05
        assertEquals("Price: 20.08 EUR", booking.priceLabel.getText());

        booking.travelDate.setText(LocalDate.now().plusDays(5).toString());
        booking.returnDate.setText(LocalDate.now().plusDays(4).toString());
        booking.bookButton.doClick();
        assertEquals("Return date cannot be before the outbound date", booking.statusLabel.getText());
    }

    @Test
    @DisplayName("TC-04: book a ticket, and a fully booked train")
    void tc04Book() {
        search("Plovdiv", "09:00");
        selectTrain("IC103");
        assertEquals(24, booking.outboundModel.getValueAt(0, 5));

        booking.bookButton.doClick();
        assertEquals("Booking RT-000003 confirmed. Total: 14.82 EUR", booking.statusLabel.getText());
        assertEquals(23, booking.outboundModel.getValueAt(0, 5));

        selectTrain("R105");
        booking.bookButton.doClick();
        assertEquals("No free seat on the selected train", booking.statusLabel.getText());
    }

    @Test
    @DisplayName("TC-05: add, edit and view a customer profile")
    void tc05Profile() {
        assertEquals("Maria Ivanova", profile.name.getText()); // view

        profile.phone.setText("+359 888 999 999");
        profile.saveButton.doClick();
        assertEquals("Profile saved", profile.statusLabel.getText());

        profile.registerButton.doClick();
        assertEquals("E-mail already registered", profile.statusLabel.getText());

        profile.railCard.setSelectedItem(RailCard.OVER_60S);
        profile.saveButton.doClick();
        assertEquals("Over 60s rail card requires age 60 or older", profile.statusLabel.getText());

        profile.railCard.setSelectedItem(RailCard.NONE);
        profile.email.setText("ivan@example.com");
        profile.name.setText("Ivan Georgiev");
        profile.registerButton.doClick();
        assertEquals("Customer registered", profile.statusLabel.getText());
        assertEquals("ivan@example.com", portal.currentCustomer());

        portal.customer.setSelectedItem(SampleData.GEORGI);
        profile.railCard.setSelectedItem(RailCard.FAMILY);
        profile.saveButton.doClick();
        assertEquals("You can only hold one type of rail card", profile.statusLabel.getText());
    }

    @Test
    @DisplayName("TC-06: view previous and upcoming reservations from all channels")
    void tc06ViewReservations() {
        assertEquals(2, reservations.model.getRowCount());

        reservations.show.setSelectedItem(ReservationsPanel.PREVIOUS);
        assertEquals("RT-000002", reservations.model.rowAt(0).reference());
        assertEquals(1, reservations.model.getRowCount());

        reservations.show.setSelectedItem(ReservationsPanel.UPCOMING);
        assertEquals("RT-000001", reservations.model.rowAt(0).reference());
        assertEquals(1, reservations.model.getRowCount());
    }

    @Test
    @DisplayName("TC-07: modify a reservation")
    void tc07Modify() {
        selectReservation(ReservationsPanel.UPCOMING);
        reservations.newTrain.setSelectedItem(train("R105"));
        reservations.changeButton.doClick();
        assertEquals("No free seat on the selected train", reservations.statusLabel.getText());

        selectReservation(ReservationsPanel.UPCOMING);
        reservations.newTrain.setSelectedItem(train("IC101"));
        reservations.changeButton.doClick();
        assertEquals("Changed RT-000001. Charge 0.78 EUR", reservations.statusLabel.getText());
    }

    @Test
    @DisplayName("TC-08: cancel a reservation; a cancelled one cannot change")
    void tc08Cancel() {
        selectReservation(ReservationsPanel.PREVIOUS);
        assertFalse(reservations.cancelButton.isEnabled());

        selectReservation(ReservationsPanel.UPCOMING);
        reservations.cancelButton.doClick();
        assertEquals("Cancelled RT-000001. Refund 14.82 EUR by " + LocalDate.now().plusDays(14),
                reservations.statusLabel.getText());

        reservations.show.setSelectedItem(ReservationsPanel.PREVIOUS);
        assertEquals(2, reservations.model.getRowCount());
    }

    @Test
    @DisplayName("TC-09: passenger types and promotions")
    void tc09PassengerTypes() {
        search("Plovdiv", "09:00");
        selectTrain("IC103");

        booking.passengerType.setSelectedItem(PassengerType.SENIOR);
        assertEquals("Price: 13.34 EUR (trip 14.82, promotion -1.48, coupon -0.00)", booking.priceLabel.getText());

        booking.passengerType.setSelectedItem(PassengerType.ADULT);
        assertEquals("Price: 14.82 EUR", booking.priceLabel.getText());
    }

    @Test
    @DisplayName("TC-10: discount coupons")
    void tc10Coupons() {
        search("Plovdiv", "09:00");
        selectTrain("IC103");

        booking.coupon.setText("NOPE");
        booking.applyCouponButton.doClick();
        assertEquals("Coupon code is unknown", booking.statusLabel.getText());
        assertFalse(booking.bookButton.isEnabled());

        booking.coupon.setText("WELCOME5");
        booking.applyCouponButton.doClick();
        assertEquals("Price: 9.82 EUR (trip 14.82, promotion -0.00, coupon -5.00)", booking.priceLabel.getText());
        booking.bookButton.doClick();
        assertTrue(booking.statusLabel.getText().endsWith("Total: 9.82 EUR"));

        selectTrain("IC103");
        booking.coupon.setText("WELCOME5");
        booking.applyCouponButton.doClick();
        assertEquals("Coupon has already been used", booking.statusLabel.getText());
    }
}
