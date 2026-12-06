package kz.cinema.pricing;

import kz.cinema.model.Session;

import java.math.BigDecimal;
import java.time.DayOfWeek;

/** Студенческий билет: скидка 30% в будни и 10% в выходные. */
public class StudentPrice implements PriceStrategy {

    private static final BigDecimal WEEKDAY_RATE = new BigDecimal("0.70");
    private static final BigDecimal WEEKEND_RATE = new BigDecimal("0.90");

    @Override
    public BigDecimal calculate(Session session) {
        DayOfWeek day = session.startTime().getDayOfWeek();
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
        return session.basePrice().multiply(weekend ? WEEKEND_RATE : WEEKDAY_RATE);
    }
}
