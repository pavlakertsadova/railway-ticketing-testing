package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import softwaretesting.railway.BookingChannel;
import softwaretesting.railway.BookingException;
import softwaretesting.railway.BookingRequest;
import softwaretesting.railway.CustomerException;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.PriceQuote;
import softwaretesting.railway.RailCard;
import softwaretesting.railway.RailwayServices;
import softwaretesting.railway.Reservation;
import softwaretesting.railway.Train;
import softwaretesting.railway.TravelPlan;

/** Search, price and book train tickets. All business rules live in the railway package. */
public class BookingPanel extends JPanel {

    private final RailwayServices services;
    private final Supplier<String> currentCustomer;
    private final Runnable afterBooking;

    final JComboBox<String> destination;
    final JTextField earliestDeparture = new JTextField("08:00", 5);
    final JButton searchButton = new JButton("Search");
    final JRadioButton oneWay = new JRadioButton("One-way", true);
    final JRadioButton roundTrip = new JRadioButton("Round trip");
    final JTextField travelDate = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
    final JTextField returnDate = new JTextField(LocalDate.now().plusDays(2).toString(), 9);
    final JComboBox<RailCard> railCard = new JComboBox<>(RailCard.values());
    final JComboBox<PassengerType> passengerType = new JComboBox<>(PassengerType.values());
    final JCheckBox withChild = new JCheckBox("Travelling with a child under 16");
    final JTextField coupon = new JTextField(9);
    final JButton applyCouponButton = new JButton("Apply");
    final JButton bookButton = new JButton("Book");
    final JLabel priceLabel = new JLabel();
    final JLabel statusLabel = new JLabel(" ");
    final RowTableModel<Train> outboundModel;
    final RowTableModel<Train> returnModel;
    final JTable outboundTable;
    final JTable returnTable;

    public BookingPanel(RailwayServices services, Supplier<String> currentCustomer, Runnable afterBooking) {
        super(new BorderLayout(8, 8));
        this.services = services;
        this.currentCustomer = currentCustomer;
        this.afterBooking = afterBooking;
        destination = new JComboBox<>(services.trainSearch().destinations().toArray(String[]::new));
        outboundModel = trainModel();
        returnModel = trainModel();
        outboundTable = Panels.table(outboundModel);
        returnTable = Panels.table(returnModel);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(Panels.row(
                new JLabel("Destination:"), destination,
                new JLabel("Earliest departure (HH:mm):"), earliestDeparture,
                searchButton), BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(2, 1, 8, 8));
        tables.add(Panels.titled("Outbound trains", new JScrollPane(outboundTable)));
        tables.add(Panels.titled("Return trains (round trip only)", new JScrollPane(returnTable)));
        add(tables, BorderLayout.CENTER);

        ButtonGroup tripType = new ButtonGroup();
        tripType.add(oneWay);
        tripType.add(roundTrip);
        JPanel bottom = new JPanel(new GridLayout(4, 1));
        bottom.add(Panels.row(oneWay, roundTrip,
                new JLabel("Travel date:"), travelDate, new JLabel("Return date:"), returnDate));
        bottom.add(Panels.row(new JLabel("Rail card:"), railCard,
                new JLabel("Passenger:"), passengerType, withChild));
        bottom.add(Panels.row(new JLabel("Coupon:"), coupon, applyCouponButton, priceLabel, bookButton));
        bottom.add(Panels.row(statusLabel));
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> search());
        outboundTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showReturnTrains();
            }
        });
        returnTable.getSelectionModel().addListSelectionListener(event -> updatePrice());
        oneWay.addActionListener(event -> showReturnTrains());
        roundTrip.addActionListener(event -> showReturnTrains());
        railCard.addActionListener(event -> updatePrice());
        passengerType.addActionListener(event -> updatePrice());
        withChild.addActionListener(event -> updatePrice());
        applyCouponButton.addActionListener(event -> updatePrice());
        bookButton.addActionListener(event -> book());
        updatePrice();
    }

    void search() {
        String message = " ";
        try {
            LocalTime earliest = LocalTime.parse(earliestDeparture.getText().strip());
            List<Train> trains = services.trainSearch().search((String) destination.getSelectedItem(), earliest);
            outboundModel.setRows(trains);
            message = trains.isEmpty() ? "No trains found" : " ";
        } catch (DateTimeParseException e) {
            message = "Enter the time as HH:mm, for example 09:30";
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }
        showReturnTrains();
        statusLabel.setText(message);
    }

    /** Selects the rail card of the customer who is now using the portal. */
    void showCardOf(String email) {
        railCard.setSelectedItem(services.customers().view(email).railCard());
    }

    private void showReturnTrains() {
        Train outbound = outboundModel.rowAt(outboundTable.getSelectedRow());
        if (roundTrip.isSelected() && outbound != null) {
            returnModel.setRows(services.trainSearch().returnTrains(outbound));
        } else {
            returnModel.setRows(List.of());
        }
        returnTable.setEnabled(roundTrip.isSelected());
        updatePrice();
    }

    /** The request for the current selection, or {@code null} if it is incomplete. */
    BookingRequest currentRequest() {
        Train outbound = outboundModel.rowAt(outboundTable.getSelectedRow());
        if (outbound == null) {
            return null;
        }
        RailCard card = (RailCard) railCard.getSelectedItem();
        PassengerType passenger = (PassengerType) passengerType.getSelectedItem();
        if (oneWay.isSelected()) {
            return BookingRequest.oneWay(outbound, card, withChild.isSelected()).forPassenger(passenger);
        }
        Train inbound = returnModel.rowAt(returnTable.getSelectedRow());
        return inbound == null
                ? null
                : BookingRequest.roundTrip(outbound, inbound, card, withChild.isSelected()).forPassenger(passenger);
    }

    private void updatePrice() {
        BookingRequest request = currentRequest();
        bookButton.setEnabled(false);
        if (request == null) {
            priceLabel.setText("Price: select a train");
            return;
        }
        try {
            priceLabel.setText(describe(services.reservations().quote(request, coupon.getText())));
            bookButton.setEnabled(true);
            statusLabel.setText(" ");
        } catch (BookingException e) {
            priceLabel.setText("Price: -");
            statusLabel.setText(e.getMessage());
        }
    }

    /** FR-2.12: the price and, when there are any, the discounts. */
    private static String describe(PriceQuote quote) {
        String price = "Price: " + quote.total() + " EUR";
        if (quote.discount().signum() == 0) {
            return price;
        }
        return price + " (trip " + quote.tripPrice() + ", promotion -" + quote.promotionDiscount()
                + ", coupon -" + quote.couponDiscount() + ")";
    }

    void book() {
        BookingRequest request = currentRequest();
        if (request == null) {
            return;
        }
        try {
            Reservation reservation = services.reservations().create(
                    currentCustomer.get(), plan(request), BookingChannel.WEB, coupon.getText());
            coupon.setText("");
            afterBooking.run();
            statusLabel.setText(
                    "Booking " + reservation.reference() + " confirmed. Total: " + reservation.price() + " EUR");
        } catch (DateTimeParseException e) {
            statusLabel.setText(Panels.DATE_FORMAT_MESSAGE);
        } catch (BookingException | CustomerException | IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private TravelPlan plan(BookingRequest request) {
        LocalDate date = LocalDate.parse(travelDate.getText().strip());
        return request.isRoundTrip()
                ? new TravelPlan(request, date, LocalDate.parse(returnDate.getText().strip()))
                : TravelPlan.oneWay(request, date);
    }

    private RowTableModel<Train> trainModel() {
        return new RowTableModel<>(
                train -> new Object[] {
                    train.number(), train.origin(), train.destination(), train.departure(), train.distanceKm(),
                    services.bookings().freeSeats(train)
                },
                "Train", "From", "To", "Departure", "Distance (km)", "Free seats");
    }
}
