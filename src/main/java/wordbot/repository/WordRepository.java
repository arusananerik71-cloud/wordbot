package wordbot.repository;

import wordbot.model.Topic;
import wordbot.model.Word;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Загружает темы и слова из файла words.txt (папка resources). */
public class WordRepository {
    private final List<Topic> topics = new ArrayList<>();

    public WordRepository(String resourceName) {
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
