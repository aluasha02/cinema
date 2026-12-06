package kz.cinema.ui.gui;

import kz.cinema.model.Movie;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.MovieService;
import kz.cinema.ui.Parse;

import javax.swing.JTextField;
import java.awt.Window;

class MoviePanel extends CrudPanel<Movie> {

    private final MovieService movies;

    MoviePanel(MovieService movies, DataChangeNotifier notifier) {
        super(movies, Movie::id, new DataTable<>(
                new String[]{"ID", "Название", "Жанр", "Длительность, мин", "Возраст"},
                m -> new Object[]{m.id(), m.title(), m.genre(), m.durationMin(), m.ageLimit() + "+"}
        ), "Добавить", notifier);
        this.movies = movies;
    }

    @Override
    protected void openForm(Movie old) {
        new MovieForm(window(), old).open();
    }

    private class MovieForm extends FormDialog {

        private final int id;
        private final JTextField title = new JTextField(24);
        private final JTextField genre = new JTextField(24);
        private final JTextField duration = new JTextField(24);
        private final JTextField ageLimit = new JTextField(24);

        MovieForm(Window owner, Movie old) {
            super(owner, old == null ? "Новый фильм" : "Изменить фильм");
            id = old == null ? 0 : old.id();
            if (old != null) {
                title.setText(old.title());
                genre.setText(old.genre());
                duration.setText("" + old.durationMin());
                ageLimit.setText("" + old.ageLimit());
            }
            addField("Название", title);
            addField("Жанр", genre);
            addField("Длительность, мин", duration);
            addField("Возраст", ageLimit);
        }

        @Override
        protected Runnable readForm() {
            Movie movie = new Movie(id, title.getText(), genre.getText(),
                    Parse.integer(duration.getText()), Parse.integer(ageLimit.getText()));
            return id == 0 ? () -> movies.add(movie) : () -> movies.update(movie);
        }
    }
}
