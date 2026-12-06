package kz.cinema;

import kz.cinema.dao.CrudDao;
import kz.cinema.dao.SessionDao;
import kz.cinema.dao.TicketDao;
import kz.cinema.dao.jdbc.JdbcHallDao;
import kz.cinema.dao.jdbc.JdbcMovieDao;
import kz.cinema.dao.jdbc.JdbcSessionDao;
import kz.cinema.dao.jdbc.JdbcTicketDao;
import kz.cinema.db.DBConnection;
import kz.cinema.model.Hall;
import kz.cinema.model.Movie;
import kz.cinema.model.TicketType;
import kz.cinema.pricing.ChildPrice;
import kz.cinema.pricing.PriceCalculator;
import kz.cinema.pricing.StandardPrice;
import kz.cinema.pricing.StudentPrice;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.HallService;
import kz.cinema.service.MovieService;
import kz.cinema.service.ReportService;
import kz.cinema.service.Schedule;
import kz.cinema.service.SessionService;
import kz.cinema.service.TicketService;

import java.util.Map;

/**
 * Собирает приложение: создаёт объекты и передаёт зависимости через конструкторы.
 * Только здесь известно, что данные лежат в MySQL.
 */
public class AppContext {

    public final DataChangeNotifier notifier = new DataChangeNotifier();
    public final MovieService movies;
    public final HallService halls;
    public final SessionService sessions;
    public final TicketService tickets;
    public final ReportService reports;

    public AppContext() {
        DBConnection db = new DBConnection();
        CrudDao<Movie> movieDao = new JdbcMovieDao(db);
        CrudDao<Hall> hallDao = new JdbcHallDao(db);
        SessionDao sessionDao = new JdbcSessionDao(db);
        TicketDao ticketDao = new JdbcTicketDao(db);

        PriceCalculator priceCalculator = new PriceCalculator(Map.of(
                TicketType.STANDARD, new StandardPrice(),
                TicketType.STUDENT, new StudentPrice(),
                TicketType.CHILD, new ChildPrice()));
        Schedule schedule = new Schedule(sessionDao);

        movies = new MovieService(movieDao, sessionDao, schedule, notifier);
        halls = new HallService(hallDao, ticketDao, notifier);
        sessions = new SessionService(sessionDao, ticketDao, schedule, notifier);
        tickets = new TicketService(ticketDao, sessionDao, priceCalculator, notifier);
        reports = new ReportService(movieDao, ticketDao);
    }
}
