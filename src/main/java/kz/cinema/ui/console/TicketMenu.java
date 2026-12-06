package kz.cinema.ui.console;

import kz.cinema.model.Hall;
import kz.cinema.model.Seat;
import kz.cinema.model.Session;
import kz.cinema.model.Ticket;
import kz.cinema.model.TicketType;
import kz.cinema.service.SessionService;
import kz.cinema.service.TicketService;
import kz.cinema.service.ValidationException;
import kz.cinema.ui.Parse;

import java.util.Set;

class TicketMenu extends CrudMenu<Ticket> {

    private static final String FORMAT = "%-4s %-22s %-17s %-24s %-8s %-5s %-6s %-13s %s";

    private final TicketService tickets;
    private final SessionService sessions;
    private final SessionMenu sessionMenu;

    TicketMenu(TicketService tickets, SessionService sessions, SessionMenu sessionMenu, ConsoleInput input) {
        super("Билеты", tickets, input);
        this.tickets = tickets;
        this.sessions = sessions;
        this.sessionMenu = sessionMenu;
    }

    @Override
    protected String header() {
        return FORMAT.formatted("ID", "Покупатель", "Сеанс", "Фильм", "Зал", "Ряд", "Место", "Вид", "Цена");
    }

    @Override
    protected String row(Ticket t) {
        Session s = t.session();
        return FORMAT.formatted(t.id(), t.customerName(), s.startTime().format(Session.TIME_FORMAT),
                s.movie().title(), s.hall().name(), t.seat().row(), t.seat().number(), t.type(), t.price());
    }

    @Override
    protected Ticket readNew() {
        sessionMenu.print("");
        Session session = input.value("ID сеанса", this::findSession);
        printSeats(session);
        Seat seat = new Seat(input.value("Ряд", Parse::integer), input.value("Место", Parse::integer));
        String customer = input.text("Покупатель");
        printTypes(session);
        TicketType type = input.value("Вид билета", TicketMenu::parseType);
        return new Ticket(0, session, customer, seat, type, null, null); // цену посчитает сервис
    }

    @Override
    protected Ticket readChanged(Ticket old) {
        Session session = input.valueOr("ID сеанса", old.session(), old.session().toString(), this::findSession);
        printSeats(session);
        Seat seat = new Seat(
                input.valueOr("Ряд", old.seat().row(), "" + old.seat().row(), Parse::integer),
                input.valueOr("Место", old.seat().number(), "" + old.seat().number(), Parse::integer));
        String customer = input.valueOr("Покупатель", old.customerName(), old.customerName(), text -> text);
        printTypes(session);
        TicketType type = input.valueOr("Вид билета", old.type(), old.type().toString(), TicketMenu::parseType);
        return new Ticket(old.id(), session, customer, seat, type, null, null);
    }

    /** Рисует схему зала: X означает занятое место. */
    private void printSeats(Session session) {
        Set<Seat> taken = tickets.takenSeats(session.id());
        Hall hall = session.hall();
        System.out.println("Схема зала «" + hall.name() + "» (X - занято, свободно "
                + (hall.capacity() - taken.size()) + "):");
        for (int row = 1; row <= hall.rowCount(); row++) {
            StringBuilder line = new StringBuilder("Ряд %2d:".formatted(row));
            for (int number = 1; number <= hall.seatsPerRow(); number++) {
                line.append(taken.contains(new Seat(row, number)) ? "  X" : "%3d".formatted(number));
            }
            System.out.println(line);
        }
    }

    private void printTypes(Session session) {
        for (TicketType type : TicketType.values()) {
            System.out.println("  " + (type.ordinal() + 1) + ". " + type
                    + " - " + tickets.priceFor(session, type) + " тг");
        }
    }

    private Session findSession(String id) {
        return sessions.getById(Parse.integer(id));
    }

    private static TicketType parseType(String text) {
        int number = Parse.integer(text);
        if (number < 1 || number > TicketType.values().length) {
            throw new ValidationException("Введите номер из списка.");
        }
        return TicketType.values()[number - 1];
    }
}
