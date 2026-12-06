package kz.cinema.dao.jdbc;

import kz.cinema.dao.TicketDao;
import kz.cinema.db.DBConnection;
import kz.cinema.model.Seat;
import kz.cinema.model.Ticket;
import kz.cinema.model.TicketType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JdbcTicketDao extends JdbcDao<Ticket> implements TicketDao {

    private static final String SELECT = "SELECT t.id AS ticket_id, t.customer_name, t.seat_row, t.seat_number, "
            + "t.ticket_type, t.price, t.sold_at, " + JdbcSessionDao.COLUMNS
            + " FROM tickets t JOIN (" + JdbcSessionDao.TABLES + ") ON s.id = t.session_id";

    public JdbcTicketDao(DBConnection db) {
        super(db);
    }

    @Override
    public int create(Ticket ticket) {
        return insert("""
                        INSERT INTO tickets
                            (session_id, customer_name, seat_row, seat_number, ticket_type, price, sold_at)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                ticket.session().id(), ticket.customerName(), ticket.seat().row(), ticket.seat().number(),
                ticket.type().name(), ticket.price(), ticket.soldAt());
    }

    @Override
    public List<Ticket> findAll() {
        return query(SELECT + " ORDER BY t.id");
    }

    @Override
    public Optional<Ticket> findById(int id) {
        return query(SELECT + " WHERE t.id = ?", id).stream().findFirst();
    }

    @Override
    public List<Ticket> search(String text) {
        return query(SELECT + " WHERE t.customer_name LIKE ? OR m.title LIKE ? ORDER BY t.id",
                like(text), like(text));
    }

    @Override
    public List<Ticket> findBySession(int sessionId) {
        return query(SELECT + " WHERE s.id = ? ORDER BY t.id", sessionId);
    }

    @Override
    public List<Ticket> findByHall(int hallId) {
        return query(SELECT + " WHERE h.id = ? ORDER BY t.id", hallId);
    }

    @Override
    public boolean update(Ticket ticket) {
        return execute("""
                        UPDATE tickets
                        SET session_id = ?, customer_name = ?, seat_row = ?, seat_number = ?,
                            ticket_type = ?, price = ?
                        WHERE id = ?
                        """,
                ticket.session().id(), ticket.customerName(), ticket.seat().row(), ticket.seat().number(),
                ticket.type().name(), ticket.price(), ticket.id());
    }

    @Override
    public boolean delete(int id) {
        return execute("DELETE FROM tickets WHERE id = ?", id);
    }

    @Override
    protected Ticket mapRow(ResultSet rs) throws SQLException {
        return new Ticket(rs.getInt("ticket_id"), JdbcSessionDao.mapSession(rs), rs.getString("customer_name"),
                new Seat(rs.getInt("seat_row"), rs.getInt("seat_number")),
                TicketType.valueOf(rs.getString("ticket_type")),
                rs.getBigDecimal("price"), rs.getObject("sold_at", LocalDateTime.class));
    }
}
