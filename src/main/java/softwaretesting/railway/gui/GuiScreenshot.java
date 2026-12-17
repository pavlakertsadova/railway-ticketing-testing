package softwaretesting.railway.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.SampleData;

/** Renders the tabs of the portal to PNG files, without opening a window. */
public final class GuiScreenshot {

    private static final Dimension SIZE = new Dimension(980, 640);
    private static final double SCALE = 2;

    private GuiScreenshot() {}

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");
        Path directory = Path.of(args.length > 0 ? args[0] : "visualizations");

        PortalPanel portal = BookingApp.createPortal();
        portal.customer.setSelectedItem(SampleData.GEORGI);

        BookingPanel booking = portal.bookingPanel;
        booking.destination.setSelectedItem("Plovdiv");
        booking.earliestDeparture.setText("09:00");
        booking.search();
        booking.outboundTable.setRowSelectionInterval(0, 0);
        booking.passengerType.setSelectedItem(PassengerType.SENIOR);
        booking.coupon.setText("WELCOME5");
        booking.applyCouponButton.doClick();
        write(booking, List.of(booking.outboundTable, booking.returnTable), directory.resolve("lab05-gui-booking.png"));

        portal.customer.setSelectedItem(SampleData.MARIA);
        portal.reservationsPanel.refresh();
        ReservationsPanel reservations = portal.reservationsPanel;
        reservations.table.setRowSelectionInterval(0, 0);
        write(reservations, List.of(reservations.table), directory.resolve("lab05-gui-reservations.png"));

        write(portal.profilePanel, List.of(), directory.resolve("lab05-gui-profile.png"));

        PromotionsPanel promotions = portal.promotionsPanel;
        write(promotions, List.of(promotions.promotionTable, promotions.couponTable), directory.resolve("lab05-gui-promotions.png"));
    }

    private static void write(Container panel, List<JTable> tables, Path output) throws IOException {
        // A JTable adds its header to the scroll pane only when shown in a window.
        for (JTable table : tables) {
            ((JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table))
                    .setColumnHeaderView(table.getTableHeader());
        }
        panel.setSize(SIZE);
        layout(panel);
        BufferedImage image = new BufferedImage(
                (int) (SIZE.width * SCALE), (int) (SIZE.height * SCALE), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.scale(SCALE, SCALE);
        graphics.setColor(panel.getBackground());
        graphics.fillRect(0, 0, SIZE.width, SIZE.height);
        panel.paint(graphics); // paint, not printAll: tables hide the selection when printing
        graphics.dispose();
        ImageIO.write(image, "png", output.toFile());
        System.out.println("Wrote " + output);
    }

    /** Without a window there is no automatic layout, so lay out every container explicitly. */
    private static void layout(Component component) {
        if (component instanceof Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                layout(child);
            }
        }
    }
}
