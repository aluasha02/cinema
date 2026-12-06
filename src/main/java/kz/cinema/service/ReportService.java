package kz.cinema.service;

import kz.cinema.dao.CrudDao;
import kz.cinema.dao.TicketDao;
import kz.cinema.model.Movie;
import kz.cinema.model.MovieStats;
import kz.cinema.model.Ticket;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Считает продажи по фильмам. */
public class ReportService {

    private final CrudDao<Movie> movieDao;
    private final TicketDao ticketDao;

    public ReportService(CrudDao<Movie> movieDao, TicketDao ticketDao) {
        this.movieDao = movieDao;
        this.ticketDao = ticketDao;
    }

    /** Статистика по всем фильмам, сначала самые прибыльные. */
    public List<MovieStats> salesByMovie() {
        // Ключ: id фильма, значение: накопленная статистика
        Map<Integer, MovieStats> statsById = new HashMap<>();
        for (Movie movie : movieDao.findAll()) {
            statsById.put(movie.id(), new MovieStats(movie.title(), 0, BigDecimal.ZERO));
        }
        for (Ticket ticket : ticketDao.findAll()) {
            statsById.computeIfPresent(ticket.session().movie().id(), (id, stats) -> stats.plus(ticket));
        }

        List<MovieStats> result = new ArrayList<>(statsById.values());
        result.sort(Comparator.comparing(MovieStats::revenue).reversed()
                .thenComparing(MovieStats::movieTitle));
        return result;
    }
}
