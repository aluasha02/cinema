package kz.cinema.ui.gui;

import kz.cinema.model.Hall;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.HallService;
import kz.cinema.ui.Parse;

import javax.swing.JTextField;
import java.awt.Window;

class HallPanel extends CrudPanel<Hall> {

    private final HallService halls;

    HallPanel(HallService halls, DataChangeNotifier notifier) {
        super(halls, Hall::id, new DataTable<>(
                new String[]{"ID", "Название", "Рядов", "Мест в ряду", "Всего мест"},
                h -> new Object[]{h.id(), h.name(), h.rowCount(), h.seatsPerRow(), h.capacity()}
        ), "Добавить", notifier);
        this.halls = halls;
    }

    @Override
    protected void openForm(Hall old) {
        new HallForm(window(), old).open();
    }

    private class HallForm extends FormDialog {

        private final int id;
        private final JTextField name = new JTextField(20);
        private final JTextField rowCount = new JTextField(20);
        private final JTextField seatsPerRow = new JTextField(20);

        HallForm(Window owner, Hall old) {
            super(owner, old == null ? "Новый зал" : "Изменить зал");
            id = old == null ? 0 : old.id();
            if (old != null) {
                name.setText(old.name());
                rowCount.setText("" + old.rowCount());
                seatsPerRow.setText("" + old.seatsPerRow());
            }
            addField("Название", name);
            addField("Рядов", rowCount);
            addField("Мест в ряду", seatsPerRow);
        }

        @Override
        protected Runnable readForm() {
            Hall hall = new Hall(id, name.getText(),
                    Parse.integer(rowCount.getText()), Parse.integer(seatsPerRow.getText()));
            return id == 0 ? () -> halls.add(hall) : () -> halls.update(hall);
        }
    }
}
