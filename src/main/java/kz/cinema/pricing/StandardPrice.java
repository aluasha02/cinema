package kz.cinema.pricing;

import kz.cinema.model.Session;

import java.math.BigDecimal;

/** Обычный билет: полная цена сеанса. */
public class StandardPrice implements PriceStrategy {

    @Override
    public BigDecimal calculate(Session session) {
        return session.basePrice();
    }
}
