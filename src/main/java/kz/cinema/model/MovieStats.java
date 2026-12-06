package kz.cinema.model;

import java.math.BigDecimal;

/** Строка отчёта: сколько билетов продано на фильм и на какую сумму. */
public record MovieStats(String movieTitle, int ticketsSold, BigDecimal revenue) {

    /** Возвращает новую статистику, в которой учтён ещё один билет. */
    public MovieStats plus(Ticket ticket) {
        return new MovieStats(movieTitle, ticketsSold + 1, revenue.add(ticket.price()));
    }
}
