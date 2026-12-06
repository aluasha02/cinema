package kz.cinema.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Единственное место, где хранятся параметры подключения к базе.
 * Значения читаются из db.properties, чтобы пароль не попал в GitHub.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "/db.properties";

    private final String url;
    private final String user;
    private final String password;

    public DBConnection() {
        Properties properties = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Не найден файл src/main/resources/db.properties. "
                                + "Создайте его по образцу db.properties.example.");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать db.properties", e);
        }
        url = properties.getProperty("db.url");
        user = properties.getProperty("db.user");
        password = properties.getProperty("db.password");
    }

    /** Открывает новое соединение. Закрывает его вызывающий код через try-with-resources. */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
