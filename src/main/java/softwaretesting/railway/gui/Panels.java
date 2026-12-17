package softwaretesting.railway.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/** Small layout helpers shared by the panels. */
final class Panels {

    static final String DATE_FORMAT_MESSAGE = "Enter dates as yyyy-MM-dd, for example 2026-12-01";

    private Panels() {}

    static JTable table(RowTableModel<?> model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        return table;
    }

    static JPanel titled(String title, Component content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content);
        return panel;
    }

    static JPanel row(Component... components) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Component component : components) {
            row.add(component);
        }
        return row;
    }

    /** A two-column form: pairs of label text and input component. */
    static JPanel form(Object... labelsAndInputs) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < labelsAndInputs.length; i += 2) {
            form.add(new JLabel((String) labelsAndInputs[i]));
            form.add((Component) labelsAndInputs[i + 1]);
        }
        return form;
    }
}
