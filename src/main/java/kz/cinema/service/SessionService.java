package kz.cinema.service;

import kz.cinema.dao.SessionDao;
import kz.cinema.dao.TicketDao;
import kz.cinema.model.Session;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class SessionService extends CrudService<Session> {

    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000");

    private final TicketDao ticketDao;
    private final Schedule schedule;

    public SessionService(SessionDao sessionDao, TicketDao ticketDao,
                          Schedule schedule, DataChangeNotifier notifier) {
        super(sessionDao, notifier);
        this.ticketDao = ticketDao;
        this.schedule = schedule;
    }

    @Override
    protected Session prepareNew(Session session) {
        checkInFuture(session);
        return prepare(session);
    }

    @Override
    protected Session prepareChanged(Session session, Session old) {
        if (!session.startTime().equals(old.startTime())) {
            checkInFuture(session);
        }
        boolean movieOrHallChanged = session.movie().id() != old.movie().id()
                || session.hall().id() != old.hall().id();
        if (movieOrHallChanged && !ticketDao.findBySession(session.id()).isEmpty()) {
            throw new ValidationException("На сеанс уже проданы билеты: фильм и зал менять нельзя.");
        }
        return prepare(session);
    }

    private Session prepare(Session session) {
        BigDecimal price = session.basePrice().setScale(2, RoundingMode.HALF_UP);
        if (price.signum() <= 0 || price.compareTo(MAX_PRICE) > 0) {
            throw new ValidationException("Цена должна быть больше 0 и не больше " + MAX_PRICE + ".");
        }
        schedule.checkHallIsFree(session);
        return new Session(session.id(), session.movie(), session.hall(), session.startTime(), price);
    }

    private static void checkInFuture(Session session) {
        if (session.startTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Время сеанса уже прошло.");
        }
    }

    @Override
    protected int idOf(Session session) {
        return session.id();
    }
}
