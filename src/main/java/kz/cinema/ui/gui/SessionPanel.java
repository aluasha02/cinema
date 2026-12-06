package kz.cinema.ui.gui;

import kz.cinema.model.Hall;
import kz.cinema.model.Movie;
import kz.cinema.model.Session;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.HallService;
import kz.cinema.service.MovieService;
import kz.cinema.service.SessionService;
import kz.cinema.service.ValidationException;
import kz.cinema.ui.Parse;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.List;

class SessionPanel extends CrudPanel<Session> {

    private final SessionService sessions;
    private final MovieService movies;
    private final HallService halls;

    SessionPanel(SessionService sessions, MovieService movies, HallService halls, DataChangeNotifier notifier) {
        super(sessions, Session::id, new DataTable<>(
                new String[]{"ID", "Начало", "Фильм", "Зал", "Цена, тг"},
                s -> new Object[]{s.id(), s.startTime().format(Session.TIME_FORMAT),
                        s.movie().title(), s.hall().name(), s.basePrice()}
        ), "Добавить", notifier);
        this.sessions = sessions;
        this.movies = movies;
        this.halls = halls;
    }

    /** Списки для формы загружаются в фоне, затем открывается окно. */
    @Override
    protected void openForm(Session old) {
        Background.run(() -> new Choices(movies.find(""), halls.find("")),
                choices -> new SessionForm(window(), old, choices).open(),
                this::showError);
    }

    private record Choices(List<Movie> movies, List<Hall> halls) {
    }

    private class SessionForm extends FormDialog {

        private final int id;
        private final JComboBox<Movie> movie;
        private final JComboBox<Hall> hall;
        private final JTextField startTime = new JTextField(20);
        private final JTextField price = new JTextField(20);

        SessionForm(Window owner, Session old, Choices choices) {
            super(owner, old == null ? "Новый сеанс" : "Изменить сеанс");
            id = old == null ? 0 : old.id();
            movie = new JComboBox<>(choices.movies().toArray(new Movie[0]));
            hall = new JComboBox<>(choices.halls().toArray(new Hall[0]));
            if (old != null) {
                movie.setSelectedItem(old.movie());
                hall.setSelectedItem(old.hall());
                startTime.setText(old.startTime().format(Session.TIME_FORMAT));
                price.setText("" + old.basePrice());
            }
            addField("Фильм", movie);
            addField("Зал", hall);
            addField("Начало (дд.мм.гггг чч:мм)", startTime);
            addField("Цена, тг", price);
        }

        @Override
        protected Runnable readForm() {
            if (movie.getSelectedItem() == null || hall.getSelectedItem() == null) {
                throw new ValidationException("Сначала добавьте хотя бы один фильм и один зал.");
            }
            Session session = new Session(id, (Movie) movie.getSelectedItem(), (Hall) hall.getSelectedItem(),
                    Parse.dateTime(startTime.getText()), Parse.price(price.getText()));
            return id == 0 ? () -> sessions.add(session) : () -> sessions.update(session);
        }
    }
}
