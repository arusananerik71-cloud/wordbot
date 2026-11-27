package wordbot.model;

import java.util.Collections;
import java.util.List;

/** Блок из 20 слов (последний блок темы может быть короче). */
public class Block {
    public static final int SIZE = 20;

    private final int number; // 1, 2, 3...
    private final List<Word> words;

    public Block(int number, List<Word> words) {
        this.number = number;
        this.words = List.copyOf(words);
    }

    public int getNumber() { return number; }
    public List<Word> getWords() { return Collections.unmodifiableList(words); }
}
