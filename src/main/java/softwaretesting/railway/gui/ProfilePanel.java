package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import softwaretesting.railway.CustomerException;
import softwaretesting.railway.CustomerProfile;
import softwaretesting.railway.Language;
import softwaretesting.railway.RailCard;
import softwaretesting.railway.RailwayServices;

/** Adds, edits and shows a customer profile (FR-5.1 to FR-5.3). */
class ProfilePanel extends JPanel {

    private final RailwayServices services;
    private final Consumer<String> afterRegistration;

    final JTextField email = new JTextField(24);
    final JTextField name = new JTextField(24);
    final JTextField phone = new JTextField(24);
    final JTextField dateOfBirth = new JTextField(24);
    final JComboBox<Language> language = new JComboBox<>(Language.values());
    final JComboBox<RailCard> railCard = new JComboBox<>(RailCard.values());
    final JButton saveButton = new JButton("Save changes");
    final JButton registerButton = new JButton("Register as new customer");
    final JLabel statusLabel = new JLabel(" ");

    ProfilePanel(RailwayServices services, Consumer<String> afterRegistration) {
        super(new BorderLayout(8, 8));
        this.services = services;
        this.afterRegistration = afterRegistration;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout());
        top.add(Panels.form(
                        "E-mail:", email,
                        "Name:", name,
                        "Phone:", phone,
                        "Date of birth (yyyy-MM-dd):", dateOfBirth,
                        "Language:", language,
                        "Rail card:", railCard),
                BorderLayout.NORTH);
        top.add(Panels.row(saveButton, registerButton), BorderLayout.CENTER);
        top.add(Panels.row(statusLabel), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        saveButton.addActionListener(event -> save());
        registerButton.addActionListener(event -> register());
    }

    void show(String customerEmail) {
        CustomerProfile profile = services.customers().view(customerEmail);
        email.setText(profile.email());
        name.setText(profile.name());
        phone.setText(profile.phone());
        dateOfBirth.setText(profile.dateOfBirth().toString());
        language.setSelectedItem(profile.language());
        railCard.setSelectedItem(profile.railCard());
        statusLabel.setText(" ");
    }

    void save() {
        try {
            services.customers().update(enteredProfile());
            statusLabel.setText("Profile saved");
        } catch (DateTimeParseException e) {
            statusLabel.setText("Enter the date as yyyy-MM-dd, for example 1990-05-31");
        } catch (CustomerException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    void register() {
        try {
            CustomerProfile profile = services.customers().register(enteredProfile());
            afterRegistration.accept(profile.email());
            statusLabel.setText("Customer registered");
        } catch (DateTimeParseException e) {
            statusLabel.setText("Enter the date as yyyy-MM-dd, for example 1990-05-31");
        } catch (CustomerException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    private CustomerProfile enteredProfile() {
        return new CustomerProfile(
                email.getText().strip(),
                name.getText().strip(),
                phone.getText().strip(),
                LocalDate.parse(dateOfBirth.getText().strip()),
                (Language) language.getSelectedItem(),
                (RailCard) railCard.getSelectedItem());
    }
}
