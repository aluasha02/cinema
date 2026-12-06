package kz.cinema.dao.jdbc;

import kz.cinema.dao.DataAccessException;
import kz.cinema.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Общий код JDBC: открыть соединение, подставить параметры, выполнить запрос, закрыть ресурсы.
 * Наследники пишут только SQL и превращают строку результата в объект.
 */
abstract class JdbcDao<T> {

    private final DBConnection db;

    protected JdbcDao(DBConnection db) {
        this.db = db;
    }

    /** Превращает текущую строку ResultSet в объект. */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** SELECT. */
    protected List<T> query(String sql, Object... params) {
        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** INSERT. Возвращает id, который назначила база. */
    protected int insert(String sql, Object... params) {
        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(statement, params);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** UPDATE или DELETE. Возвращает true, если нужная строка нашлась. */
    protected boolean execute(String sql, Object... params) {
        try (Connection connection = db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setParams(statement, params);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** Шаблон для LIKE. Символы % и _ из ввода ищутся как обычный текст. */
    protected static String like(String text) {
        String escaped = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private static void setParams(PreparedStatement statement, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]); // параметры JDBC нумеруются с 1
        }
    }
}
