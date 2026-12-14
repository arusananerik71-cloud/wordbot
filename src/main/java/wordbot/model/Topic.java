package wordbot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Topic {
    private final String name;
    private final List<Block> blocks;
    private final List<Word> allWords;

    public Topic(String name, List<Word> allWords) {
        if (name == null || name.isBlank() || allWords == null || allWords.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.name = name.trim();
        this.allWords = List.copyOf(allWords);

        List<Block> built = new ArrayList<>();
        for (int i = 0; i < this.allWords.size(); i += Block.SIZE) {
            int end = Math.min(i + Block.SIZE, this.allWords.size());
            built.add(new Block(i / Block.SIZE + 1, this.allWords.subList(i, end)));
        }
        this.blocks = List.copyOf(built);
    }

    public String getName() {
        return name;
    }

    public int getBlockCount() {
        return blocks.size();
    }

    public List<Block> getBlocks() {
        return blocks;
    }

    public Block getBlock(int number) {
        if (number < 1 || number > blocks.size()) {
            throw new IllegalArgumentException();
        }
        return blocks.get(number - 1);
    }

    public List<Word> getWordsUpTo(int blockNumber) {
        if (blockNumber < 0) {
            throw new IllegalArgumentException();
        }
        List<Word> result = new ArrayList<>();
        for (int i = 0; i < blockNumber && i < blocks.size(); i++) {
            result.addAll(blocks.get(i).getWords());
        }
        return Collections.unmodifiableList(result);
    }

    public List<Word> getAllWords() {
        return allWords;
    }

    public int getWordCount() {
        return allWords.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Topic other)) return false;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
