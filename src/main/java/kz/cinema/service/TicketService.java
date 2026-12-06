package kz.cinema.service;

import kz.cinema.dao.SessionDao;
import kz.cinema.dao.TicketDao;
import kz.cinema.model.Seat;
import kz.cinema.model.Session;
import kz.cinema.model.Ticket;
import kz.cinema.model.TicketType;
import kz.cinema.pricing.PriceCalculator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

/** Продажа, изменение и возврат билетов. Цену всегда считает сервис, а не интерфейс. */
public class TicketService extends CrudService<Ticket> {

    private final TicketDao ticketDao;
    private final SessionDao sessionDao;
    private final PriceCalculator priceCalculator;

    public TicketService(TicketDao ticketDao, SessionDao sessionDao,
                         PriceCalculator priceCalculator, DataChangeNotifier notifier) {
        super(ticketDao, notifier);
        this.ticketDao = ticketDao;
        this.sessionDao = sessionDao;
        this.priceCalculator = priceCalculator;
    }

    /** Продаёт билет и возвращает его id. */
    public int sell(Session session, String customerName, Seat seat, TicketType type) {
        return add(new Ticket(0, session, customerName, seat, type, null, null));
    }

    /** Меняет данные билета. */
    public void change(int ticketId, Session session, String customerName, Seat seat, TicketType type) {
        update(new Ticket(ticketId, session, customerName, seat, type, null, null));
    }

    public BigDecimal priceFor(Session session, TicketType type) {
        return priceCalculator.calculate(session, type);
    }

    /** Цена после изменения: если сеанс и вид билета прежние, остаётся цена, по которой билет продали. */
    public BigDecimal priceForChange(Ticket old, Session session, TicketType type) {
        boolean nothingChanged = session.id() == old.session().id() && type == old.type();
        return nothingChanged ? old.price() : priceFor(session, type);
    }

    /** Занятые места сеанса. HashSet не хранит повторов и быстро отвечает на contains. */
    public Set<Seat> takenSeats(int sessionId) {
        Set<Seat> taken = new HashSet<>();
        for (Ticket ticket : ticketDao.findBySession(sessionId)) {
            taken.add(ticket.seat());
        }
        return taken;
    }

    @Override
    protected Ticket prepareNew(Ticket ticket) {
        Session session = loadSession(ticket.session().id());
        checkNotStarted(session);
        Set<Seat> taken = takenSeats(session.id());
        return build(ticket, session, taken, priceFor(session, ticket.type()),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    @Override
    protected Ticket prepareChanged(Ticket ticket, Ticket old) {
        Session session = loadSession(ticket.session().id());
        Set<Seat> taken = takenSeats(session.id());
        if (session.id() == old.session().id()) {
            taken.remove(old.seat()); // собственное место билета не считается занятым
        } else {
            checkNotStarted(session);
        }
        return build(ticket, session, taken, priceForChange(old, session, ticket.type()), old.soldAt());
    }

    private static Ticket build(Ticket ticket, Session session, Set<Seat> taken,
                                BigDecimal price, LocalDateTime soldAt) {
        String name = Check.text(ticket.customerName(), "Покупатель", 100);
        if (!session.hall().contains(ticket.seat())) {
            throw new ValidationException("В зале «" + session.hall().name() + "» нет такого места: "
                    + ticket.seat() + ".");
        }
        if (taken.contains(ticket.seat())) {
            throw new ValidationException("Место уже занято: " + ticket.seat() + ".");
        }
        return new Ticket(ticket.id(), session, name, ticket.seat(), ticket.type(), price, soldAt);
    }

    /** Берёт из базы свежие данные сеанса: цена или зал могли измениться. */
    private Session loadSession(int id) {
        return sessionDao.findById(id)
                .orElseThrow(() -> new ValidationException("Сеанс с ID " + id + " не найден."));
    }

    private static void checkNotStarted(Session session) {
        if (session.startTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Сеанс уже начался, билет продать нельзя.");
        }
    }

    @Override
    protected int idOf(Ticket ticket) {
        return ticket.id();
    }
}
