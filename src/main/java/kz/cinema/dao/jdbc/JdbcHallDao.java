package kz.cinema.dao.jdbc;

import kz.cinema.dao.CrudDao;
import kz.cinema.db.DBConnection;
import kz.cinema.model.Hall;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcHallDao extends JdbcDao<Hall> implements CrudDao<Hall> {

    public JdbcHallDao(DBConnection db) {
        super(db);
    }

    @Override
    public int create(Hall hall) {
        return insert("INSERT INTO halls (name, row_count, seats_per_row) VALUES (?, ?, ?)",
                hall.name(), hall.rowCount(), hall.seatsPerRow());
    }

    @Override
    public List<Hall> findAll() {
        return query("SELECT * FROM halls ORDER BY id");
    }

    @Override
    public Optional<Hall> findById(int id) {
        return query("SELECT * FROM halls WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Hall> search(String text) {
        return query("SELECT * FROM halls WHERE name LIKE ? ORDER BY id", like(text));
    }

    @Override
    public boolean update(Hall hall) {
        return execute("UPDATE halls SET name = ?, row_count = ?, seats_per_row = ? WHERE id = ?",
                hall.name(), hall.rowCount(), hall.seatsPerRow(), hall.id());
    }

    @Override
    public boolean delete(int id) {
        return execute("DELETE FROM halls WHERE id = ?", id);
    }

    @Override
    protected Hall mapRow(ResultSet rs) throws SQLException {
        return new Hall(rs.getInt("id"), rs.getString("name"),
                rs.getInt("row_count"), rs.getInt("seats_per_row"));
    }
}
