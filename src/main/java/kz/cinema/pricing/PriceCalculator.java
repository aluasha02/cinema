package kz.cinema.pricing;

import kz.cinema.model.Session;
import kz.cinema.model.TicketType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Находит в Map нужную стратегию по виду билета и считает цену. */
public class PriceCalculator {

    private final Map<TicketType, PriceStrategy> strategies;

    public PriceCalculator(Map<TicketType, PriceStrategy> strategies) {
        this.strategies = strategies;
    }

    public BigDecimal calculate(Session session, TicketType type) {
        PriceStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalStateException("Нет правила цены для вида билета: " + type);
        }
        return strategy.calculate(session).setScale(2, RoundingMode.HALF_UP);
    }
}
