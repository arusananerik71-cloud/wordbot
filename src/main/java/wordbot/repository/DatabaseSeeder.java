package wordbot.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

public final class DatabaseSeeder {
    private DatabaseSeeder() {
    }

    public static boolean seedIfEmpty(Database db) {
        Objects.requireNonNull(db);
        try (Connection c = db.connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT count(*) FROM topics")) {
            rs.next();
            if (rs.getInt(1) > 0) return false;
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка проверки таблицы topics: " + e.getMessage(), e);
        }
        db.executeSqlResource("/seed.sql");
        return true;
    }
}
