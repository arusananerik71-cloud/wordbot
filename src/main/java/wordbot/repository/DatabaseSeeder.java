package wordbot.repository;

import wordbot.model.Topic;
import wordbot.model.Word;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Первичная загрузка словаря из words.txt в базу данных. */
public class DatabaseSeeder {

    /** Загружает темы и слова, если таблица тем пуста. Возвращает true, если загрузка была сделана. */
    public static boolean seedIfEmpty(Database db, List<Topic> topics) {
        try (Connection c = db.connect()) {
            c.setAutoCommit(false);
            try {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT count(*) FROM topics")) {
                    rs.next();
                    if (rs.getInt(1) > 0) return false;
                }
                try (PreparedStatement insTopic = c.prepareStatement(
                             "INSERT INTO topics(name, emoji, position) VALUES (?, ?, ?) RETURNING id");
                     PreparedStatement insWord = c.prepareStatement(
                             "INSERT INTO words(topic_id, position, foreign_word, translation) VALUES (?, ?, ?, ?)")) {
                    int topicPos = 1;
                    for (Topic t : topics) {
                        insTopic.setString(1, t.getName());
                        insTopic.setString(2, t.getEmoji());
                        insTopic.setInt(3, topicPos++);
                        int topicId;
                        try (ResultSet rs = insTopic.executeQuery()) {
                            rs.next();
                            topicId = rs.getInt(1);
                        }
                        int wordPos = 1;
                        for (Word w : t.getAllWords()) {
                            insWord.setInt(1, topicId);
                            insWord.setInt(2, wordPos++);
                            insWord.setString(3, w.getForeign());
                            insWord.setString(4, w.getTranslation());
                            insWord.addBatch();
                        }
                        insWord.executeBatch();
                    }
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось загрузить словарь в базу: " + e.getMessage(), e);
        }
    }
}
