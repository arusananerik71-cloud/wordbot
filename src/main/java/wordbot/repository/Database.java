package wordbot.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
        if (url == null || url.isBlank() || user == null || user.isBlank()) {
            throw new IllegalArgumentException();
        }
        this.url = url;
        this.user = user;
        this.password = Objects.requireNonNull(password);
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void initSchema() {
        executeSqlResource("/schema.sql");
    }

    public void executeSqlResource(String resourcePath) {
        Objects.requireNonNull(resourcePath);
        String sql;
        try (InputStream in = Database.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalStateException("Не найден файл " + resourcePath);
            }
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения " + resourcePath, e);
        }

        List<String> statements = splitSqlStatements(sql);
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try (Statement st = c.createStatement()) {
                for (String stmt : statements) {
                    st.execute(stmt);
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка SQL (" + resourcePath + "): " + e.getMessage(), e);
        }
    }

    private static List<String> splitSqlStatements(String sql) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        int len = sql.length();

        for (int i = 0; i < len; i++) {
            char c = sql.charAt(i);
            if (!inQuote) {
                if (c == '-' && i + 1 < len && sql.charAt(i + 1) == '-') {
                    while (i < len && sql.charAt(i) != '\n') i++;
                    continue;
                }
                if (c == '\'') {
                    inQuote = true;
                    current.append(c);
                } else if (c == ';') {
                    String text = current.toString().trim();
                    if (!text.isEmpty()) result.add(text);
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            } else {
                current.append(c);
                if (c == '\'') {
                    if (i + 1 < len && sql.charAt(i + 1) == '\'') {
                        current.append('\'');
                        i++;
                    } else {
                        inQuote = false;
                    }
                }
            }
        }
        String tail = current.toString().trim();
        if (!tail.isEmpty()) result.add(tail);
        return result;
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
