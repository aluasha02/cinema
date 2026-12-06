package kz.cinema.dao.jdbc;

import kz.cinema.dao.CrudDao;
import kz.cinema.db.DBConnection;
import kz.cinema.model.Movie;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcMovieDao extends JdbcDao<Movie> implements CrudDao<Movie> {

    public JdbcMovieDao(DBConnection db) {
        super(db);
    }

    @Override
    public int create(Movie movie) {
        return insert("INSERT INTO movies (title, genre, duration_min, age_limit) VALUES (?, ?, ?, ?)",
                movie.title(), movie.genre(), movie.durationMin(), movie.ageLimit());
    }

    @Override
    public List<Movie> findAll() {
        return query("SELECT * FROM movies ORDER BY id");
    }

    @Override
    public Optional<Movie> findById(int id) {
        return query("SELECT * FROM movies WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Movie> search(String text) {
        return query("SELECT * FROM movies WHERE title LIKE ? OR genre LIKE ? ORDER BY id",
                like(text), like(text));
    }

    @Override
    public boolean update(Movie movie) {
        return execute("UPDATE movies SET title = ?, genre = ?, duration_min = ?, age_limit = ? WHERE id = ?",
                movie.title(), movie.genre(), movie.durationMin(), movie.ageLimit(), movie.id());
    }

    @Override
    public boolean delete(int id) {
        return execute("DELETE FROM movies WHERE id = ?", id);
    }

    @Override
    protected Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(rs.getInt("id"), rs.getString("title"), rs.getString("genre"),
                rs.getInt("duration_min"), rs.getInt("age_limit"));
    }
}
