package kz.cinema.pricing;

import kz.cinema.model.Session;

import java.math.BigDecimal;

/**
 * Паттерн Strategy: правило расчёта цены билета.
 * Новая скидка добавляется новым классом, TicketService менять не нужно.
 */
public interface PriceStrategy {

    BigDecimal calculate(Session session);
}
