package wordbot.repository;

import wordbot.model.Topic;
import wordbot.model.Word;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Хранит темы и слова. Источник: база данных PostgreSQL или файл words.txt (папка resources). */
public class WordRepository {
    private final List<Topic> topics = new ArrayList<>();

    /** Словарь из файла (консольный режим и первичная загрузка в базу). */
    public WordRepository(String resourceName) {
        topics.addAll(parseFile(resourceName));
    }

    private WordRepository(List<Topic> loaded) {
        topics.addAll(loaded);
    }

    /** Словарь из базы данных. */
    public static WordRepository fromDatabase(Database db) {
        List<Topic> result = new ArrayList<>();
        String sql = "SELECT t.id, t.name, t.emoji, w.foreign_word, w.translation "
                + "FROM topics t JOIN words w ON w.topic_id = t.id ORDER BY t.position, w.position";
        try (Connection c = db.connect(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int currentId = -1;
            String name = null, emoji = "";
            List<Word> words = new ArrayList<>();
            while (rs.next()) {
                int id = rs.getInt(1);
                if (id != currentId) {
                    if (name != null) result.add(new Topic(name, emoji, words));
                    currentId = id;
                    name = rs.getString(2);
                    emoji = rs.getString(3);
                    words = new ArrayList<>();
                }
                words.add(new Word(rs.getString(4), rs.getString(5)));
            }
            if (name != null) result.add(new Topic(name, emoji, words));
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось прочитать словарь из базы: " + e.getMessage(), e);
        }
        if (result.isEmpty()) throw new IllegalStateException("В базе нет слов");
        return new WordRepository(result);
    }

    /** Читает темы и слова из файла в папке resources. */
    public static List<Topic> parseFile(String resourceName) {
        List<Topic> topics = new ArrayList<>();
        try (InputStream in = WordRepository.class.getResourceAsStream(resourceName)) {
            if (in == null) throw new IllegalStateException("Не найден файл словаря " + resourceName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String name = null, emoji = "";
            List<Word> words = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("# ")) continue;
                if (line.startsWith("#")) {
                    if (name != null) topics.add(new Topic(name, emoji, words));
                    String[] head = line.substring(1).split("\\|", 2);
                    name = head[0].trim();
                    emoji = head.length > 1 ? head[1].trim() : "";
                    words = new ArrayList<>();
                } else {
                    String[] parts = line.split(";", 2);
                    if (parts.length == 2) words.add(new Word(parts[0].trim(), parts[1].trim()));
                }
            }
            if (name != null) topics.add(new Topic(name, emoji, words));
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения словаря", e);
        }
        return topics;
    }

    public List<Topic> getTopics() { return Collections.unmodifiableList(topics); }

    public Topic getTopic(int index) { return topics.get(index); }

    public int indexOf(Topic topic) { return topics.indexOf(topic); }

    public List<Word> getAllWords() {
        List<Word> all = new ArrayList<>();
        for (Topic t : topics) all.addAll(t.getAllWords());
        return all;
    }

    public int getTotalWordCount() { return getAllWords().size(); }
}
