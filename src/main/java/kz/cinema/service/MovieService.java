package kz.cinema.service;

import kz.cinema.dao.CrudDao;
import kz.cinema.dao.SessionDao;
import kz.cinema.model.Movie;
import kz.cinema.model.Session;

public class MovieService extends CrudService<Movie> {

    private final SessionDao sessionDao;
    private final Schedule schedule;

    public MovieService(CrudDao<Movie> movieDao, SessionDao sessionDao,
                        Schedule schedule, DataChangeNotifier notifier) {
        super(movieDao, notifier);
        this.sessionDao = sessionDao;
        this.schedule = schedule;
    }

    @Override
    protected Movie prepareNew(Movie movie) {
        String title = Check.text(movie.title(), "Название", 150);
        String genre = Check.text(movie.genre(), "Жанр", 50);
        Check.range(movie.durationMin(), "Длительность", 1, 600);
        Check.range(movie.ageLimit(), "Возраст", 0, 21);
        return new Movie(movie.id(), title, genre, movie.durationMin(), movie.ageLimit());
    }

    @Override
    protected Movie prepareChanged(Movie movie, Movie old) {
        Movie prepared = prepareNew(movie);
        if (prepared.durationMin() > old.durationMin()) {
            checkSessionsStillFit(prepared);
        }
        return prepared;
    }

    /** Фильм стал длиннее: его сеансы не должны залезть на следующие в том же зале. */
    private void checkSessionsStillFit(Movie movie) {
        for (Session session : sessionDao.findAll()) {
            if (session.movie().id() == movie.id()) {
                schedule.checkHallIsFree(new Session(session.id(), movie, session.hall(),
                        session.startTime(), session.basePrice()));
            }
        }
    }

    @Override
    protected int idOf(Movie movie) {
        return movie.id();
    }
}
