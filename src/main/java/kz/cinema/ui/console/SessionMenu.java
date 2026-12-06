package kz.cinema.ui.console;

import kz.cinema.model.Hall;
import kz.cinema.model.Movie;
import kz.cinema.model.Session;
import kz.cinema.service.HallService;
import kz.cinema.service.MovieService;
import kz.cinema.service.SessionService;
import kz.cinema.ui.Parse;

class SessionMenu extends CrudMenu<Session> {

    private static final String FORMAT = "%-4s %-17s %-30s %-12s %s";

    private final MovieService movies;
    private final HallService halls;
    private final MovieMenu movieMenu;
    private final HallMenu hallMenu;

    SessionMenu(SessionService service, MovieService movies, HallService halls,
                MovieMenu movieMenu, HallMenu hallMenu, ConsoleInput input) {
        super("Сеансы", service, input);
        this.movies = movies;
        this.halls = halls;
        this.movieMenu = movieMenu;
        this.hallMenu = hallMenu;
    }

    @Override
    protected String header() {
        return FORMAT.formatted("ID", "Начало", "Фильм", "Зал", "Цена");
    }

    @Override
    protected String row(Session s) {
        return FORMAT.formatted(s.id(), s.startTime().format(Session.TIME_FORMAT),
                s.movie().title(), s.hall().name(), s.basePrice());
    }

    @Override
    protected Session readNew() {
        movieMenu.print("");
        Movie movie = input.value("ID фильма", this::findMovie);
        hallMenu.print("");
        Hall hall = input.value("ID зала", this::findHall);
        return new Session(0, movie, hall,
                input.value("Начало (дд.мм.гггг чч:мм)", Parse::dateTime),
                input.value("Цена", Parse::price));
    }

    @Override
    protected Session readChanged(Session old) {
        return new Session(old.id(),
                input.valueOr("ID фильма", old.movie(), old.movie().title(), this::findMovie),
                input.valueOr("ID зала", old.hall(), old.hall().name(), this::findHall),
                input.valueOr("Начало", old.startTime(), old.startTime().format(Session.TIME_FORMAT), Parse::dateTime),
                input.valueOr("Цена", old.basePrice(), "" + old.basePrice(), Parse::price));
    }

    private Movie findMovie(String id) {
        return movies.getById(Parse.integer(id));
    }

    private Hall findHall(String id) {
        return halls.getById(Parse.integer(id));
    }
}
