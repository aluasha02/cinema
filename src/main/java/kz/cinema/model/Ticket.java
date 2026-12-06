package kz.cinema.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Проданный билет. Цена фиксируется в момент продажи. */
public record Ticket(int id, Session session, String customerName, Seat seat,
                     TicketType type, BigDecimal price, LocalDateTime soldAt) {
}
