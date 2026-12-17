package softwaretesting.railway.gui;

import java.awt.Dimension;
import java.time.Clock;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import softwaretesting.railway.SampleData;

/** Starts the portal GUI with the sample data. */
public final class BookingApp {

    private BookingApp() {}

    public static PortalPanel createPortal() {
        return new PortalPanel(SampleData.services(Clock.systemDefaultZone()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Railway Ticketing Portal");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(createPortal());
            frame.setMinimumSize(new Dimension(920, 680));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
