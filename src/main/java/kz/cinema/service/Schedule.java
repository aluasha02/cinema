package kz.cinema.service;

import kz.cinema.dao.SessionDao;
import kz.cinema.model.Session;

/** Следит, чтобы в одном зале не шли два сеанса одновременно. */
public class Schedule {

    private final SessionDao sessionDao;

    public Schedule(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    public void checkHallIsFree(Session candidate) {
        for (Session other : sessionDao.findByHall(candidate.hall().id())) {
            if (other.id() != candidate.id() && other.overlaps(candidate)) {
                throw new ValidationException("Сеанс «" + candidate + "» пересекается с другим: «" + other
                        + "», конец в " + other.endTime().format(Session.TIME_FORMAT) + ".");
            }
        }
    }
}
