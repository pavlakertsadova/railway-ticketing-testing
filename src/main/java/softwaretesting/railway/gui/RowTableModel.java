package softwaretesting.railway.gui;

import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/** A read-only table that shows a list of objects, one per row. */
class RowTableModel<T> extends AbstractTableModel {

    private final String[] columns;
    private final Function<T, Object[]> toRow;
    private List<T> rows = List.of();

    RowTableModel(Function<T, Object[]> toRow, String... columns) {
        this.toRow = toRow;
        this.columns = columns;
    }

    void setRows(List<T> rows) {
        this.rows = List.copyOf(rows);
        fireTableDataChanged();
    }

    /** The object in the row, or {@code null} if no such row exists, for example when nothing is selected. */
    T rowAt(int row) {
        return row < 0 || row >= rows.size() ? null : rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        return toRow.apply(rows.get(row))[column];
    }
}
