package kz.cinema.model;

/** Фильм. У ещё не сохранённого фильма id = 0. */
public record Movie(int id, String title, String genre, int durationMin, int ageLimit) {

    @Override
    public String toString() {
        return title + " (" + ageLimit + "+, " + durationMin + " мин)";
    }
}
