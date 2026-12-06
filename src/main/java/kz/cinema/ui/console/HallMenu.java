package kz.cinema.ui.console;

import kz.cinema.model.Hall;
import kz.cinema.service.HallService;
import kz.cinema.ui.Parse;

class HallMenu extends CrudMenu<Hall> {

    private static final String FORMAT = "%-4s %-20s %-7s %-12s %s";

    HallMenu(HallService service, ConsoleInput input) {
        super("Залы", service, input);
    }

    @Override
    protected String header() {
        return FORMAT.formatted("ID", "Название", "Рядов", "Мест в ряду", "Всего мест");
    }

    @Override
    protected String row(Hall h) {
        return FORMAT.formatted(h.id(), h.name(), h.rowCount(), h.seatsPerRow(), h.capacity());
    }

    @Override
    protected Hall readNew() {
        return new Hall(0,
                input.text("Название"),
                input.value("Рядов", Parse::integer),
                input.value("Мест в ряду", Parse::integer));
    }

    @Override
    protected Hall readChanged(Hall old) {
        return new Hall(old.id(),
                input.valueOr("Название", old.name(), old.name(), text -> text),
                input.valueOr("Рядов", old.rowCount(), "" + old.rowCount(), Parse::integer),
                input.valueOr("Мест в ряду", old.seatsPerRow(), "" + old.seatsPerRow(), Parse::integer));
    }
}
