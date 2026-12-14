package wordbot.model;

import java.util.List;

public final class Block {
    public static final int SIZE = 20;

    private final int number;
    private final List<Word> words;

    public Block(int number, List<Word> words) {
        if (number < 1 || words == null || words.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.number = number;
        this.words = List.copyOf(words);
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return words.size();
    }

    public List<Word> getWords() {
        return words;
    }
}
