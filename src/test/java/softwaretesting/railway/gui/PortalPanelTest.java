package softwaretesting.railway.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.RailCard;
import softwaretesting.railway.RailwayServices;
import softwaretesting.railway.ReservationStatus;
import softwaretesting.railway.SampleData;

/** Drives the tabs of the portal without a window (headless), with the real services. */
@DisplayName("Portal GUI")
class PortalPanelTest {

    RailwayServices services;
    PortalPanel portal;
    BookingPanel booking;

    @BeforeEach
    void createPortal() {
        services = SampleData.services(Clock.systemDefaultZone());
        portal = new PortalPanel(services);
        booking = portal.bookingPanel;
    }

    void selectTrainToPlovdiv() {
        booking.destination.setSelectedItem("Plovdiv");
        booking.earliestDeparture.setText("09:00");
        booking.search();
        booking.outboundTable.setRowSelectionInterval(0, 0); // IC103 12:00, 156 km, saver: 14.82 EUR
    }

    @Test
    @DisplayName("Booking creates a reservation that the reservations tab shows")
    void bookingShowsInReservations() {
        selectTrainToPlovdiv();
        int before = portal.reservationsPanel.model.getRowCount();

        booking.bookButton.doClick();

        assertEquals("Booking RT-000003 confirmed. Total: 14.82 EUR", booking.statusLabel.getText());
        assertEquals(before + 1, portal.reservationsPanel.model.getRowCount());
    }

    @Test
    @DisplayName("Passenger type and coupon change the price")
    void passengerTypeAndCoupon() {
        selectTrainToPlovdiv();

        booking.passengerType.setSelectedItem(PassengerType.SENIOR); // 10 %: 14.82 - 1.48
        assertEquals("Price: 13.34 EUR (trip 14.82, promotion -1.48, coupon -0.00)", booking.priceLabel.getText());

        booking.coupon.setText("WELCOME5");
        booking.applyCouponButton.doClick();
        assertEquals("Price: 8.34 EUR (trip 14.82, promotion -1.48, coupon -5.00)", booking.priceLabel.getText());
    }

    @Test
    @DisplayName("An invalid coupon shows the reason and blocks the booking")
    void invalidCoupon() {
        selectTrainToPlovdiv();

        booking.coupon.setText("NOPE");
        booking.applyCouponButton.doClick();

        assertEquals("Coupon code is unknown", booking.statusLabel.getText());
        assertFalse(booking.bookButton.isEnabled());
    }

    @Test
    @DisplayName("A rail card the customer does not hold cannot be booked")
    void railCardNotHeld() {
        selectTrainToPlovdiv();
        booking.railCard.setSelectedItem(RailCard.OVER_60S);

        booking.book();

        assertEquals("The customer does not hold this rail card", booking.statusLabel.getText());
    }

    @Test
    @DisplayName("An invalid travel date shows a message")
    void invalidTravelDate() {
        selectTrainToPlovdiv();
        booking.travelDate.setText("tomorrow");

        booking.book();

        assertEquals("Enter dates as yyyy-MM-dd, for example 2026-12-01", booking.statusLabel.getText());
    }

    @Test
    @DisplayName("Reservations can be filtered, changed and cancelled")
    void reservationsTab() {
        ReservationsPanel panel = portal.reservationsPanel;
        panel.show.setSelectedItem(ReservationsPanel.PREVIOUS);
        assertEquals(1, panel.model.getRowCount()); // the cancelled sample reservation
        panel.table.setRowSelectionInterval(0, 0);
        assertFalse(panel.changeButton.isEnabled()); // FR-4.7

        panel.show.setSelectedItem(ReservationsPanel.UPCOMING);
        assertEquals(1, panel.model.getRowCount());
        panel.table.setRowSelectionInterval(0, 0);
        assertTrue(panel.changeButton.isEnabled());

        panel.newDate.setText(LocalDate.now().plusDays(20).toString());
        panel.changeButton.doClick();
        assertEquals("Changed RT-000001. The price is the same", panel.statusLabel.getText());

        panel.table.setRowSelectionInterval(0, 0);
        panel.cancelButton.doClick();
        assertTrue(panel.statusLabel.getText().startsWith("Cancelled RT-000001. Refund 14.82 EUR by "));
        assertEquals(ReservationStatus.CANCELLED, services.reservations().reservationsOf(SampleData.MARIA).get(1).status());
    }

    @Test
    @DisplayName("Selecting a customer shows the profile and the rail card")
    void customerSelection() {
        portal.customer.setSelectedItem(SampleData.GEORGI);

        assertEquals("Georgi Petrov", portal.profilePanel.name.getText());
        assertEquals(RailCard.OVER_60S, booking.railCard.getSelectedItem());
    }

    @Test
    @DisplayName("A profile can be edited and a new customer registered")
    void profileTab() {
        ProfilePanel panel = portal.profilePanel;
        panel.phone.setText("+359 111");
        panel.saveButton.doClick();
        assertEquals("Profile saved", panel.statusLabel.getText());
        assertEquals("+359 111", services.customers().view(SampleData.MARIA).phone());

        panel.registerButton.doClick();
        assertEquals("E-mail already registered", panel.statusLabel.getText());

        panel.email.setText("new@example.com");
        panel.registerButton.doClick();
        assertEquals("new@example.com", portal.currentCustomer());
        assertEquals("Customer registered", panel.statusLabel.getText());

        panel.dateOfBirth.setText("not a date");
        panel.saveButton.doClick();
        assertTrue(panel.statusLabel.getText().startsWith("Enter the date as yyyy-MM-dd"));
    }

    @Test
    @DisplayName("Promotions and coupons can be added and deactivated")
    void promotionsTab() {
        PromotionsPanel panel = portal.promotionsPanel;
        panel.promotionName.setText("Black Friday");
        panel.percent.setText("20");
        panel.forAdult.setSelected(true);
        panel.addPromotionButton.doClick();
        assertEquals("Promotion added", panel.statusLabel.getText());
        assertEquals(3, panel.promotionModel.getRowCount());

        selectTrainToPlovdiv();
        assertTrue(booking.priceLabel.getText().startsWith("Price: 11.86 EUR"));

        panel.promotionTable.setRowSelectionInterval(2, 2);
        panel.deactivateButton.doClick();
        assertEquals("Promotion deactivated", panel.statusLabel.getText());

        panel.couponCode.setText("TEN");
        panel.couponValue.setText("ten");
        panel.addCouponButton.doClick();
        assertEquals("Enter numbers for the discount, the value and the maximum uses", panel.statusLabel.getText());

        panel.couponValue.setText("10");
        panel.addCouponButton.doClick();
        assertEquals("Coupon added", panel.statusLabel.getText());
        assertEquals(2, panel.couponModel.getRowCount());
    }
}
