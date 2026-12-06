package kz.cinema.model;

/** Кинозал: прямоугольник из rowCount рядов по seatsPerRow мест. */
public record Hall(int id, String name, int rowCount, int seatsPerRow) {

    public int capacity() {
        return rowCount * seatsPerRow;
    }

    /** Есть ли в зале такое место. */
    public boolean contains(Seat seat) {
        return seat.row() >= 1 && seat.row() <= rowCount
                && seat.number() >= 1 && seat.number() <= seatsPerRow;
    }

    @Override
    public String toString() {
        return name + " (" + capacity() + " мест)";
    }
}
