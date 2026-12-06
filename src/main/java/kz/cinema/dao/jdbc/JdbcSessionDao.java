package kz.cinema.dao.jdbc;

import kz.cinema.dao.SessionDao;
import kz.cinema.db.DBConnection;
import kz.cinema.model.Hall;
import kz.cinema.model.Movie;
import kz.cinema.model.Session;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcSessionDao extends JdbcDao<Session> implements SessionDao {

    // Этими же столбцами и таблицами пользуется JdbcTicketDao
    static final String COLUMNS = """
            s.id AS session_id, s.start_time, s.base_price,
            m.id AS movie_id, m.title, m.genre, m.duration_min, m.age_limit,
            h.id AS hall_id, h.name AS hall_name, h.row_count, h.seats_per_row
            """;
    static final String TABLES = """
            sessions s
            JOIN movies m ON m.id = s.movie_id
            JOIN halls h ON h.id = s.hall_id
            """;

    private static final String SELECT = "SELECT " + COLUMNS + " FROM " + TABLES;

    public JdbcSessionDao(DBConnection db) {
        super(db);
    }

    @Override
    public int create(Session session) {
        return insert("INSERT INTO sessions (movie_id, hall_id, start_time, base_price) VALUES (?, ?, ?, ?)",
                session.movie().id(), session.hall().id(), session.startTime(), session.basePrice());
    }

    @Override
    public List<Session> findAll() {
        return query(SELECT + " ORDER BY s.start_time");
    }

    @Override
    public Optional<Session> findById(int id) {
        return query(SELECT + " WHERE s.id = ?", id).stream().findFirst();
    }

    @Override
    public List<Session> search(String text) {
        return query(SELECT + " WHERE m.title LIKE ? OR h.name LIKE ? ORDER BY s.start_time",
                like(text), like(text));
    }

    @Override
    public List<Session> findByHall(int hallId) {
        return query(SELECT + " WHERE h.id = ? ORDER BY s.start_time", hallId);
    }

    @Override
    public boolean update(Session session) {
        return execute("UPDATE sessions SET movie_id = ?, hall_id = ?, start_time = ?, base_price = ? WHERE id = ?",
                session.movie().id(), session.hall().id(), session.startTime(), session.basePrice(), session.id());
    }

    @Override
    public boolean delete(int id) {
        return execute("DELETE FROM sessions WHERE id = ?", id);
    }

    @Override
    protected Session mapRow(ResultSet rs) throws SQLException {
        return mapSession(rs);
    }

    static Session mapSession(ResultSet rs) throws SQLException {
        Movie movie = new Movie(rs.getInt("movie_id"), rs.getString("title"), rs.getString("genre"),
                rs.getInt("duration_min"), rs.getInt("age_limit"));
        Hall hall = new Hall(rs.getInt("hall_id"), rs.getString("hall_name"),
                rs.getInt("row_count"), rs.getInt("seats_per_row"));
        return new Session(rs.getInt("session_id"), movie, hall,
                rs.getObject("start_time", LocalDateTime.class), rs.getBigDecimal("base_price"));
    }
}
