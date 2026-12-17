package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import softwaretesting.railway.RailwayServices;

/** The whole portal: the current customer on top and one tab per function. */
public class PortalPanel extends JPanel {

    private final RailwayServices services;

    final JComboBox<String> customer;
    final JTabbedPane tabs = new JTabbedPane();
    final BookingPanel bookingPanel;
    final ReservationsPanel reservationsPanel;
    final ProfilePanel profilePanel;
    final PromotionsPanel promotionsPanel;

    public PortalPanel(RailwayServices services) {
        super(new BorderLayout());
        this.services = services;
        customer = new JComboBox<>(services.customers().emails().toArray(String[]::new));
        bookingPanel = new BookingPanel(services, this::currentCustomer, this::refreshAfterSeatChange);
        reservationsPanel = new ReservationsPanel(services, this::currentCustomer, this::refreshAfterSeatChange);
        profilePanel = new ProfilePanel(services, this::selectNewCustomer);
        promotionsPanel = new PromotionsPanel(services);

        tabs.addTab("Book tickets", bookingPanel);
        tabs.addTab("My reservations", reservationsPanel);
        tabs.addTab("Customer profile", profilePanel);
        tabs.addTab("Promotions and coupons", promotionsPanel);
        add(Panels.row(new JLabel("Customer:"), customer), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        customer.addActionListener(event -> showCurrentCustomer());
        tabs.addChangeListener(event -> {
            reservationsPanel.refresh();
            promotionsPanel.refresh();
        });
        showCurrentCustomer();
    }

    String currentCustomer() {
        return (String) customer.getSelectedItem();
    }

    private void showCurrentCustomer() {
        bookingPanel.showCardOf(currentCustomer());
        reservationsPanel.refresh();
        profilePanel.show(currentCustomer());
    }

    private void selectNewCustomer(String email) {
        customer.setModel(new DefaultComboBoxModel<>(services.customers().emails().toArray(String[]::new)));
        customer.setSelectedItem(email);
        showCurrentCustomer();
    }

    private void refreshAfterSeatChange() {
        bookingPanel.outboundModel.fireTableDataChanged();
        bookingPanel.returnModel.fireTableDataChanged();
        reservationsPanel.refresh();
    }
}
