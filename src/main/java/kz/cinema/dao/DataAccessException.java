package kz.cinema.dao;

import java.sql.SQLException;

/** Ошибка базы данных с сообщением, понятным пользователю. */
public class DataAccessException extends RuntimeException {

    // Коды ошибок MySQL
    private static final int DUPLICATE_ENTRY = 1062;
    private static final int ROW_IS_REFERENCED = 1451;
    private static final int NO_REFERENCED_ROW = 1452;
    private static final int ACCESS_DENIED = 1045;
    private static final int UNKNOWN_DATABASE = 1049;

    public DataAccessException(SQLException cause) {
        super(describe(cause), cause);
    }

    private static String describe(SQLException e) {
        // SQLState, начинающийся с 08, означает проблему с соединением
        if (e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            return "Нет связи с базой данных. Проверьте, что MySQL запущен и db.url указан верно.";
        }
        return switch (e.getErrorCode()) {
            case DUPLICATE_ENTRY -> "Такая запись уже существует.";
            case ROW_IS_REFERENCED -> "Нельзя удалить: запись используется в других таблицах.";
            case NO_REFERENCED_ROW -> "Связанная запись не найдена, возможно, её уже удалили.";
            case ACCESS_DENIED -> "Неверный логин или пароль MySQL. Проверьте db.properties.";
            case UNKNOWN_DATABASE -> "База cinema не найдена. Сначала выполните sql/schema.sql.";
            default -> "Ошибка базы данных: " + e.getMessage();
        };
    }
}
