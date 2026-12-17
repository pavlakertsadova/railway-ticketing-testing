package softwaretesting.railway.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import softwaretesting.railway.RailCard;

/** Drives the GUI without a window (headless). */
class BookingPanelTest {

    final BookingPanel panel = BookingApp.createPortal().bookingPanel;

    @Test
    void searchShowsTrainsAndSelectionShowsPrice() {
        panel.destination.setSelectedItem("Plovdiv");
        panel.earliestDeparture.setText("09:00");
        panel.search();

        assertEquals(3, panel.outboundModel.getRowCount()); // IC103, R105, IC107
        assertFalse(panel.bookButton.isEnabled());

        panel.outboundTable.setRowSelectionInterval(0, 0); // IC103 12:00, 156 km, saver
        assertEquals("Price: 14.82 EUR", panel.priceLabel.getText());
        assertTrue(panel.bookButton.isEnabled());
    }

    @Test
    void roundTripNeedsReturnTrain() {
        panel.destination.setSelectedItem("Plovdiv");
        panel.search();
        panel.outboundTable.setRowSelectionInterval(0, 0);
        panel.roundTrip.doClick();

        assertEquals(2, panel.returnModel.getRowCount()); // IC102, IC104
        assertFalse(panel.bookButton.isEnabled());

        panel.returnTable.setRowSelectionInterval(1, 1); // IC104 18:05, rush hour
        panel.railCard.setSelectedItem(RailCard.OVER_60S);
        // IC103 at 12:00: 15.60 * 0.95 * 0.66; IC104 at 18:05: 15.60 * 0.66
        assertEquals("Price: 20.08 EUR", panel.priceLabel.getText());
    }

    @Test
    void invalidTimeShowsMessage() {
        panel.earliestDeparture.setText("9 o'clock");
        panel.search();

        assertEquals("Enter the time as HH:mm, for example 09:30", panel.statusLabel.getText());
    }
}
