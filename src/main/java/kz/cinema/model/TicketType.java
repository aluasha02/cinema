package kz.cinema.model;

/** Вид билета. Правило расчёта цены для каждого вида лежит в пакете pricing. */
public enum TicketType {
    STANDARD("Обычный"),
    STUDENT("Студенческий"),
    CHILD("Детский");

    private final String label;

    TicketType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
