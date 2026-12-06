package kz.cinema.ui.console;

import kz.cinema.model.Movie;
import kz.cinema.service.MovieService;
import kz.cinema.ui.Parse;

class MovieMenu extends CrudMenu<Movie> {

    private static final String FORMAT = "%-4s %-30s %-16s %-6s %s";

    MovieMenu(MovieService service, ConsoleInput input) {
        super("Фильмы", service, input);
    }

    @Override
    protected String header() {
        return FORMAT.formatted("ID", "Название", "Жанр", "Мин", "Возраст");
    }

    @Override
    protected String row(Movie m) {
        return FORMAT.formatted(m.id(), m.title(), m.genre(), m.durationMin(), m.ageLimit() + "+");
    }

    @Override
    protected Movie readNew() {
        return new Movie(0,
                input.text("Название"),
                input.text("Жанр"),
                input.value("Длительность, мин", Parse::integer),
                input.value("Возраст (например, 12)", Parse::integer));
    }

    @Override
    protected Movie readChanged(Movie old) {
        return new Movie(old.id(),
                input.valueOr("Название", old.title(), old.title(), text -> text),
                input.valueOr("Жанр", old.genre(), old.genre(), text -> text),
                input.valueOr("Длительность, мин", old.durationMin(), "" + old.durationMin(), Parse::integer),
                input.valueOr("Возраст", old.ageLimit(), "" + old.ageLimit(), Parse::integer));
    }
}
