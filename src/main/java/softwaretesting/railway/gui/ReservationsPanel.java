package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import softwaretesting.railway.BookingException;
import softwaretesting.railway.BookingRequest;
import softwaretesting.railway.Cancellation;
import softwaretesting.railway.CustomerException;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.RailwayServices;
import softwaretesting.railway.Reservation;
import softwaretesting.railway.ReservationChange;
import softwaretesting.railway.Train;
import softwaretesting.railway.TravelPlan;

/** Shows the reservations of the current customer and changes or cancels the selected one. */
class ReservationsPanel extends JPanel {

    static final String ALL = "All";
    static final String UPCOMING = "Upcoming";
    static final String PREVIOUS = "Previous";
    private static final int TRAIN_COLUMN_WIDTH = 300;

    private final RailwayServices services;
    private final Supplier<String> currentCustomer;
    private final Runnable afterChange;

    final JComboBox<String> show = new JComboBox<>(new String[] {ALL, UPCOMING, PREVIOUS});
    final RowTableModel<Reservation> model = new RowTableModel<>(
            ReservationsPanel::toRow, "Reference", "Train", "Passenger", "Date", "Return", "Channel", "Price", "Status");
    final JTable table = Panels.table(model);
    final JComboBox<Train> newTrain = new JComboBox<>();
    final JTextField newDate = new JTextField(9);
    final JComboBox<PassengerType> newPassenger = new JComboBox<>(PassengerType.values());
    final JCheckBox newWithChild = new JCheckBox("With a child");
    final JButton changeButton = new JButton("Change reservation");
    final JButton cancelButton = new JButton("Cancel reservation");
    final JLabel statusLabel = new JLabel(" ");

    ReservationsPanel(RailwayServices services, Supplier<String> currentCustomer, Runnable afterChange) {
        super(new BorderLayout(8, 8));
        this.services = services;
        this.currentCustomer = currentCustomer;
        this.afterChange = afterChange;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        table.getColumnModel().getColumn(1).setPreferredWidth(TRAIN_COLUMN_WIDTH);
        add(Panels.row(new JLabel("Show:"), show), BorderLayout.NORTH);
        add(Panels.titled("Reservations from all booking channels", new JScrollPane(table)), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.add(Panels.row(new JLabel("Train:"), newTrain, new JLabel("Date:"), newDate,
                new JLabel("Passenger:"), newPassenger, newWithChild));
        bottom.add(Panels.row(changeButton, cancelButton));
        bottom.add(Panels.row(statusLabel));
        add(bottom, BorderLayout.SOUTH);

        show.addActionListener(event -> refresh());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelected();
            }
        });
        changeButton.addActionListener(event -> change());
        cancelButton.addActionListener(event -> cancel());
        refresh();
    }

    void refresh() {
        String email = currentCustomer.get();
        List<Reservation> reservations = switch ((String) show.getSelectedItem()) {
            case UPCOMING -> services.reservations().upcoming(email);
            case PREVIOUS -> services.reservations().previous(email);
            default -> services.reservations().reservationsOf(email);
        };
        model.setRows(reservations);
        showSelected();
    }

    /** FR-4.7: reservations that can no longer change have no active change and cancel buttons. */
    private void showSelected() {
        Reservation selected = selected();
        boolean canChange = selected != null && services.reservations().canChange(selected);
        changeButton.setEnabled(canChange);
        cancelButton.setEnabled(canChange);
        if (selected == null) {
            return;
        }
        BookingRequest request = selected.plan().request();
        Train outbound = request.outbound();
        newTrain.setModel(new DefaultComboBoxModel<>(
                services.trainSearch().trainsBetween(outbound.origin(), outbound.destination()).toArray(Train[]::new)));
        newTrain.setSelectedItem(outbound);
        newDate.setText(selected.plan().travelDate().toString());
        newPassenger.setSelectedItem(request.passengerType());
        newWithChild.setSelected(request.withChild());
    }

    void change() {
        Reservation selected = selected();
        if (selected == null) {
            return;
        }
        try {
            BookingRequest request = selected.plan().request().changedTo(
                    (Train) newTrain.getSelectedItem(),
                    newWithChild.isSelected(),
                    (PassengerType) newPassenger.getSelectedItem());
            TravelPlan plan = new TravelPlan(
                    request, LocalDate.parse(newDate.getText().strip()), selected.plan().returnDate());
            ReservationChange result =
                    services.reservations().change(currentCustomer.get(), selected.reference(), plan);
            refresh();
            afterChange.run();
            statusLabel.setText(describe(result));
        } catch (DateTimeParseException e) {
            statusLabel.setText(Panels.DATE_FORMAT_MESSAGE);
        } catch (BookingException | CustomerException | IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    void cancel() {
        Reservation selected = selected();
        if (selected == null) {
            return;
        }
        try {
            Cancellation result = services.reservations().cancel(currentCustomer.get(), selected.reference());
            refresh();
            afterChange.run();
            statusLabel.setText("Cancelled " + result.reservation().reference() + ". Refund " + result.refund()
                    + " EUR by " + result.refundDueBy());
        } catch (BookingException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private Reservation selected() {
        return model.rowAt(table.getSelectedRow());
    }

    private static String describe(ReservationChange result) {
        String reference = "Changed " + result.reservation().reference() + ". ";
        return switch (result.difference().signum()) {
            case 1 -> reference + "Charge " + result.difference() + " EUR";
            case -1 -> reference + "Refund " + result.difference().negate() + " EUR";
            default -> reference + "The price is the same";
        };
    }

    private static Object[] toRow(Reservation reservation) {
        BookingRequest request = reservation.plan().request();
        String trains = request.outbound().number() + " " + request.outbound().origin() + " - "
                + request.outbound().destination()
                + (request.isRoundTrip() ? ", back with " + request.inbound().number() : "");
        return new Object[] {
            reservation.reference(), trains, request.passengerType(), reservation.plan().travelDate(),
            reservation.plan().returnDate(), reservation.channel(), reservation.price(), reservation.status()
        };
    }
}
