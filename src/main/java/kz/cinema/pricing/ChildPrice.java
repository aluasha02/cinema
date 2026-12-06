package kz.cinema.pricing;

import kz.cinema.model.Session;

import java.math.BigDecimal;

/** Детский билет: половина цены в любой день. */
public class ChildPrice implements PriceStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.50");

    @Override
    public BigDecimal calculate(Session session) {
        return session.basePrice().multiply(RATE);
    }
}
