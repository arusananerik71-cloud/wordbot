package wordbot.repository;

import wordbot.model.TestResult;
import wordbot.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * Хранит пользователей в PostgreSQL. Пользователь читается из базы при первом обращении,
 * дальше живёт в памяти, а после каждого действия сохраняется обратно (метод save).
 */
public class PostgresUserRepository implements UserRepository {
    private final Database db;
    private final Map<Long, User> users = new HashMap<>();

    public PostgresUserRepository(Database db) {
        this.db = db;
    }

    @Override
    public synchronized User get(long id) {
        User user = users.get(id);
        if (user == null) {
            user = load(id);
            users.put(id, user);
        }
        return user;
    }

    @Override
    public synchronized void reset(long id) {
        users.put(id, new User(id));
    }

    private User load(long id) {
        User user = new User(id);
        try (Connection c = db.connect()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT t.name, p.passed_blocks FROM topic_progress p "
                            + "JOIN topics t ON t.id = p.topic_id WHERE p.user_id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) user.setPassedBlocks(rs.getString(1), rs.getInt(2));
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT label, correct, total, passed, created_at FROM test_results "
                            + "WHERE user_id = ? ORDER BY id")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        user.addResult(new TestResult(rs.getString(1), rs.getInt(2), rs.getInt(3),
                                rs.getBoolean(4), rs.getTimestamp(5).toInstant()));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось прочитать пользователя из базы: " + e.getMessage(), e);
        }
        return user;
    }

    /** Записывает прогресс и историю пользователя одной транзакцией: либо всё, либо ничего. */
    @Override
    public synchronized void save(long userId) {
        User user = get(userId);
        try (Connection c = db.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users(id) VALUES (?) ON CONFLICT DO NOTHING")) {
                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM topic_progress WHERE user_id = ?")) {
                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO topic_progress(user_id, topic_id, passed_blocks) "
                                + "SELECT ?, id, ? FROM topics WHERE name = ?")) {
                    for (Map.Entry<String, Integer> e : user.getPassedBlocksMap().entrySet()) {
                        ps.setLong(1, userId);
                        ps.setInt(2, e.getValue());
                        ps.setString(3, e.getKey());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM test_results WHERE user_id = ?")) {
                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO test_results(user_id, label, correct, total, passed, created_at) "
                                + "VALUES (?, ?, ?, ?, ?, ?)")) {
                    for (TestResult r : user.getHistory()) {
                        ps.setLong(1, userId);
                        ps.setString(2, r.getLabel());
                        ps.setInt(3, r.getCorrect());
                        ps.setInt(4, r.getTotal());
                        ps.setBoolean(5, r.isPassed());
                        ps.setTimestamp(6, Timestamp.from(r.getTime()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось сохранить пользователя в базу: " + e.getMessage(), e);
        }
    }
}
