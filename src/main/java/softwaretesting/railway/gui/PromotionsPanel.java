package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import softwaretesting.railway.BookingException;
import softwaretesting.railway.Coupon;
import softwaretesting.railway.PassengerType;
import softwaretesting.railway.Promotion;
import softwaretesting.railway.RailwayServices;

/** For administrators: promotions per passenger type and coupons (FR-6.2, FR-6.3). */
class PromotionsPanel extends JPanel {

    private final RailwayServices services;

    final RowTableModel<Promotion> promotionModel = new RowTableModel<>(
            promotion -> new Object[] {
                promotion.name(), promotion.percent() + " %", types(promotion), promotion.validFrom(),
                promotion.validUntil(), promotion.uses() + " / " + promotion.maxUses(),
                promotion.active() ? "yes" : "no"
            },
            "Name", "Discount", "Passenger types", "From", "Until", "Uses", "Active");
    final RowTableModel<Coupon> couponModel = new RowTableModel<>(
            coupon -> new Object[] {
                coupon.code(), coupon.value() + " EUR", coupon.validUntil(), coupon.used() ? "yes" : "no"
            },
            "Code", "Value", "Valid until", "Used");
    final JTable promotionTable = Panels.table(promotionModel);
    final JTable couponTable = Panels.table(couponModel);

    final JTextField promotionName = new JTextField(12);
    final JTextField percent = new JTextField(4);
    final JTextField validFrom = new JTextField(LocalDate.now().toString(), 9);
    final JTextField validUntil = new JTextField(LocalDate.now().plusDays(30).toString(), 9);
    final JTextField maxUses = new JTextField("100", 4);
    final JCheckBox forAdult = new JCheckBox(PassengerType.ADULT.toString());
    final JCheckBox forChild = new JCheckBox(PassengerType.CHILD.toString());
    final JCheckBox forSenior = new JCheckBox(PassengerType.SENIOR.toString());
    final JButton addPromotionButton = new JButton("Add promotion");
    final JButton deactivateButton = new JButton("Deactivate selected");

    final JTextField couponCode = new JTextField(10);
    final JTextField couponValue = new JTextField(5);
    final JTextField couponUntil = new JTextField(LocalDate.now().plusDays(30).toString(), 9);
    final JButton addCouponButton = new JButton("Add coupon");
    final JLabel statusLabel = new JLabel(" ");

    PromotionsPanel(RailwayServices services) {
        super(new BorderLayout(8, 8));
        this.services = services;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tables = new JPanel(new GridLayout(2, 1, 8, 8));
        tables.add(Panels.titled("Promotions", new JScrollPane(promotionTable)));
        tables.add(Panels.titled("Coupons", new JScrollPane(couponTable)));
        add(tables, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(4, 1));
        bottom.add(Panels.row(new JLabel("Name:"), promotionName, new JLabel("%:"), percent,
                new JLabel("From:"), validFrom, new JLabel("Until:"), validUntil, new JLabel("Max uses:"), maxUses));
        bottom.add(Panels.row(forAdult, forChild, forSenior, addPromotionButton, deactivateButton));
        bottom.add(Panels.row(new JLabel("Coupon code:"), couponCode, new JLabel("Value (EUR):"), couponValue,
                new JLabel("Valid until:"), couponUntil, addCouponButton));
        bottom.add(Panels.row(statusLabel));
        add(bottom, BorderLayout.SOUTH);

        addPromotionButton.addActionListener(event -> addPromotion());
        deactivateButton.addActionListener(event -> deactivate());
        addCouponButton.addActionListener(event -> addCoupon());
        refresh();
    }

    void refresh() {
        promotionModel.setRows(services.discounts().promotions());
        couponModel.setRows(services.discounts().coupons());
    }

    void addPromotion() {
        run("Promotion added", () -> services.discounts().addPromotion(Promotion.of(
                promotionName.getText().strip(),
                percent.getText().strip(),
                LocalDate.parse(validFrom.getText().strip()),
                LocalDate.parse(validUntil.getText().strip()),
                Integer.parseInt(maxUses.getText().strip()),
                selectedTypes())));
    }

    void deactivate() {
        Promotion selected = promotionModel.rowAt(promotionTable.getSelectedRow());
        if (selected != null) {
            run("Promotion deactivated", () -> services.discounts().deactivatePromotion(selected.name()));
        }
    }

    void addCoupon() {
        run("Coupon added", () -> services.discounts().addCoupon(new Coupon(
                couponCode.getText().strip(),
                new BigDecimal(couponValue.getText().strip()),
                LocalDate.parse(couponUntil.getText().strip()),
                false)));
    }

    private void run(String successMessage, Runnable action) {
        try {
            action.run();
            refresh();
            statusLabel.setText(successMessage);
        } catch (DateTimeParseException e) {
            statusLabel.setText(Panels.DATE_FORMAT_MESSAGE);
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter numbers for the discount, the value and the maximum uses");
        } catch (BookingException | IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private Set<PassengerType> selectedTypes() {
        Set<PassengerType> types = EnumSet.noneOf(PassengerType.class);
        if (forAdult.isSelected()) {
            types.add(PassengerType.ADULT);
        }
        if (forChild.isSelected()) {
            types.add(PassengerType.CHILD);
        }
        if (forSenior.isSelected()) {
            types.add(PassengerType.SENIOR);
        }
        return types;
    }

    private static String types(Promotion promotion) {
        return promotion.passengerTypes().stream()
                .sorted()
                .map(PassengerType::toString)
                .collect(Collectors.joining(", "));
    }
}
