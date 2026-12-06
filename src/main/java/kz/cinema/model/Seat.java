package kz.cinema.model;

/**
 * Место в зале. record сам создаёт equals и hashCode,
 * поэтому места можно хранить в HashSet и быстро искать через contains.
 */
public record Seat(int row, int number) {

    @Override
    public String toString() {
        return "ряд " + row + ", место " + number;
    }
}
