package kz.cinema.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/** Сеанс: показ фильма в зале в определённое время. */
public record Session(int id, Movie movie, Hall hall, LocalDateTime startTime, BigDecimal basePrice) {

    // STRICT не пропускает несуществующие даты вроде 31.02
    public static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    public LocalDateTime endTime() {
        return startTime.plusMinutes(movie.durationMin());
    }

    /** Пересекаются ли два сеанса по времени. */
    public boolean overlaps(Session other) {
        return startTime.isBefore(other.endTime()) && other.startTime.isBefore(endTime());
    }

    @Override
    public String toString() {
        return startTime.format(TIME_FORMAT) + ", " + movie.title() + ", " + hall.name();
    }
}
