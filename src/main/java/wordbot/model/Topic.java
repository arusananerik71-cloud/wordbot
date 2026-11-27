package wordbot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Тема: название и слова, разбитые на блоки. */
public class Topic {
    private final String name;
    private final String emoji;
    private final List<Block> blocks = new ArrayList<>();

    /** Принимает все слова темы и сам делит их на блоки по Block.SIZE. */
    public Topic(String name, String emoji, List<Word> allWords) {
        this.name = name;
        this.emoji = emoji;
        for (int i = 0; i < allWords.size(); i += Block.SIZE) {
            int end = Math.min(i + Block.SIZE, allWords.size());
            blocks.add(new Block(i / Block.SIZE + 1, allWords.subList(i, end)));
        }
    }

    public String getName() { return name; }
    public String getEmoji() { return emoji; }
    public String getTitle() { return emoji + " " + name; }
    public int getBlockCount() { return blocks.size(); }
    public List<Block> getBlocks() { return Collections.unmodifiableList(blocks); }

    /** Блок по номеру (с единицы). */
    public Block getBlock(int number) { return blocks.get(number - 1); }

    /** Все слова с 1-го по указанный блок включительно. */
    public List<Word> getWordsUpTo(int blockNumber) {
        List<Word> result = new ArrayList<>();
        for (int i = 0; i < blockNumber && i < blocks.size(); i++) {
            result.addAll(blocks.get(i).getWords());
        }
        return result;
    }

    public List<Word> getAllWords() { return getWordsUpTo(blocks.size()); }
    public int getWordCount() { return getAllWords().size(); }
}
