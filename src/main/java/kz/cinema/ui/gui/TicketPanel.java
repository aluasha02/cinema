package kz.cinema.ui.gui;

import kz.cinema.model.Seat;
import kz.cinema.model.Session;
import kz.cinema.model.Ticket;
import kz.cinema.model.TicketType;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.SessionService;
import kz.cinema.service.TicketService;
import kz.cinema.service.ValidationException;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.Window;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

class TicketPanel extends CrudPanel<Ticket> {

    private final TicketService tickets;
    private final SessionService sessions;

    TicketPanel(TicketService tickets, SessionService sessions, DataChangeNotifier notifier) {
        super(tickets, Ticket::id, new DataTable<>(
                new String[]{"ID", "Покупатель", "Сеанс", "Фильм", "Зал", "Ряд", "Место", "Вид", "Цена, тг"},
                t -> new Object[]{t.id(), t.customerName(), t.session().startTime().format(Session.TIME_FORMAT),
                        t.session().movie().title(), t.session().hall().name(),
                        t.seat().row(), t.seat().number(), t.type(), t.price()}
        ), "Продать билет", notifier);
        this.tickets = tickets;
        this.sessions = sessions;
    }

    @Override
    protected void openForm(Ticket old) {
        Background.run(() -> availableSessions(old),
                available -> new TicketForm(window(), old, available).open(),
                this::showError);
    }

    /** Убирает из списка начавшиеся сеансы. Сеанс изменяемого билета остаётся в любом случае. */
    private List<Session> availableSessions(Ticket old) {
        List<Session> result = sessions.find("");
        LocalDateTime now = LocalDateTime.now();
        Iterator<Session> iterator = result.iterator();
        while (iterator.hasNext()) {
            Session session = iterator.next();
            boolean current = old != null && session.id() == old.session().id();
            if (!current && session.startTime().isBefore(now)) {
                iterator.remove(); // удалять при переборе безопасно только через Iterator
            }
        }
        return result;
    }

    private class TicketForm extends FormDialog {

        private final Ticket old;
        private final JComboBox<Session> session;
        private final JComboBox<TicketType> type = new JComboBox<>(TicketType.values());
        private final JTextField customer = new JTextField(30);
        private final SeatPicker seats = new SeatPicker();
        private final JLabel price = new JLabel(" ");

        TicketForm(Window owner, Ticket old, List<Session> available) {
            super(owner, old == null ? "Продажа билета" : "Изменить билет");
            this.old = old;
            session = new JComboBox<>(available.toArray(new Session[0]));
            if (old != null) {
                for (Session item : available) {
                    if (item.id() == old.session().id()) {
                        session.setSelectedItem(item);
                    }
                }
                customer.setText(old.customerName());
                type.setSelectedItem(old.type());
            }

            JScrollPane seatsScroll = new JScrollPane(seats);
            seatsScroll.setPreferredSize(new Dimension(620, 300));
            addField("Сеанс", session);
            addField("Место", seatsScroll);
            addField("Покупатель", customer);
            addField("Вид билета", type);
            addField("Цена", price);

            session.addActionListener(e -> {
                loadSeats();
                updatePrice();
            });
            type.addActionListener(e -> updatePrice());
            loadSeats();
            updatePrice();
        }

        private Session selectedSession() {
            return (Session) session.getSelectedItem();
        }

        private TicketType selectedType() {
            return (TicketType) type.getSelectedItem();
        }

        private void loadSeats() {
            seats.clear();
            Session requested = selectedSession();
            if (requested == null) {
                return;
            }
            Seat ownSeat = old != null && old.session().id() == requested.id() ? old.seat() : null;
            Background.run(() -> tickets.takenSeats(requested.id()), taken -> {
                if (requested == selectedSession()) { // пока шла загрузка, могли выбрать другой сеанс
                    taken.remove(ownSeat);
                    seats.showHall(requested.hall(), taken, ownSeat);
                }
            }, error -> Dialogs.error(this, error));
        }

        private void updatePrice() {
            Session current = selectedSession();
            if (current != null) {
                price.setText((old == null
                        ? tickets.priceFor(current, selectedType())
                        : tickets.priceForChange(old, current, selectedType())) + " тг");
            }
        }

        @Override
        protected Runnable readForm() {
            Session chosen = selectedSession();
            Seat seat = seats.getSelectedSeat();
            TicketType chosenType = selectedType();
            String name = customer.getText();
            if (chosen == null) {
                throw new ValidationException("Нет будущих сеансов. Сначала добавьте сеанс.");
            }
            if (seat == null) {
                throw new ValidationException("Выберите место на схеме зала.");
            }
            return old == null
                    ? () -> tickets.sell(chosen, name, seat, chosenType)
                    : () -> tickets.change(old.id(), chosen, name, seat, chosenType);
        }
    }
}
