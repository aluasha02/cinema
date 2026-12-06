package kz.cinema.ui.gui;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.function.Function;

/** Таблица только для чтения, которая помнит объекты своих строк. */
class DataTable<T> extends JTable {

    private final Function<T, Object[]> toRow;
    private List<T> items = List.of();

    DataTable(String[] columns, Function<T, Object[]> toRow) {
        super(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        this.toRow = toRow;
        setRowHeight(26);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        for (int i = 0; i < columns.length; i++) {
            switch (columns[i]) {
                case "ID", "Ряд", "Место" -> getColumnModel().getColumn(i).setMaxWidth(60);
                default -> { } // остальным столбцам достаётся свободное место
            }
        }
    }

    void setItems(List<T> items) {
        this.items = items;
        DefaultTableModel model = (DefaultTableModel) getModel();
        model.setRowCount(0);
        for (T item : items) {
            model.addRow(toRow.apply(item));
        }
    }

    /** Выбранный объект или null. */
    T getSelectedItem() {
        int row = getSelectedRow();
        return row < 0 ? null : items.get(row);
    }
}
