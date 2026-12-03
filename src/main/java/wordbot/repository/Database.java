package wordbot.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Подключение к PostgreSQL. Адрес, имя и пароль берутся из переменных окружения
 * DB_URL, DB_USER, DB_PASSWORD; если их нет, используются значения для локальной базы wordbot.
 */
public class Database {
    private final String url;
    private final String user;
    private final String password;

    public Database() {
        this(env("DB_URL", "jdbc:postgresql://localhost:5432/wordbot"),
             env("DB_USER", "postgres"),
             env("DB_PASSWORD", "postgres"));
    }

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Новое соединение. Закрывать нужно вызывающему коду (try-with-resources). */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Создаёт таблицы из schema.sql, если их ещё нет. */
    public void initSchema() {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IllegalStateException("Не найден файл schema.sql");
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection c = connect(); Statement st = c.createStatement()) {
                for (String command : sql.split(";")) {
                    String text = withoutComments(command);
                    if (!text.isBlank()) st.execute(text);
                }
            }
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Не удалось создать таблицы: " + e.getMessage(), e);
        }
    }

    private static String withoutComments(String command) {
        StringBuilder sb = new StringBuilder();
        for (String line : command.split("\n")) {
            if (!line.trim().startsWith("--")) sb.append(line).append('\n');
        }
        return sb.toString().trim();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
