package wordbot.repository;

import wordbot.model.Topic;
import wordbot.model.Word;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PostgresWordRepository implements WordRepository {
    private final List<Topic> topics;

    public PostgresWordRepository(Database db) {
        Objects.requireNonNull(db);
        this.topics = List.copyOf(loadFromDatabase(db));
    }

    private static List<Topic> loadFromDatabase(Database db) {
        List<Topic> result = new ArrayList<>();
        String sql = "SELECT t.id, t.name, w.foreign_word, w.translation "
                + "FROM topics t JOIN words w ON w.topic_id = t.id ORDER BY t.position, w.position";
        try (Connection c = db.connect(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int currentId = -1;
            String name = null;
            List<Word> words = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt(1);
                if (id != currentId) {
                    if (name != null) result.add(new Topic(name, words));
                    currentId = id;
                    name = rs.getString(2);
                    words = new ArrayList<>();
                }
                words.add(new Word(rs.getString(3), rs.getString(4)));
            }
            if (name != null) result.add(new Topic(name, words));
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка чтения словаря из БД: " + e.getMessage(), e);
        }
        if (result.isEmpty()) {
            throw new IllegalStateException("В базе нет слов");
        }
        return result;
    }

    @Override
    public List<Topic> getTopics() {
        return topics;
    }

    @Override
    public Topic getTopic(int index) {
        if (index < 0 || index >= topics.size()) {
            throw new IllegalArgumentException();
        }
        return topics.get(index);
    }

    @Override
    public int indexOf(Topic topic) {
        return topics.indexOf(topic);
    }

    @Override
    public List<Word> getAllWords() {
        List<Word> all = new ArrayList<>();
        for (Topic t : topics) {
            all.addAll(t.getAllWords());
        }
        return Collections.unmodifiableList(all);
    }

    @Override
    public int getTotalWordCount() {
        int total = 0;
        for (Topic t : topics) {
            total += t.getWordCount();
        }
        return total;
    }
}
