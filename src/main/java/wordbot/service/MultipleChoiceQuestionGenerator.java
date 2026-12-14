package wordbot.service;

import wordbot.model.Question;
import wordbot.model.Word;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class MultipleChoiceQuestionGenerator implements QuestionGenerator {
    private static final int OPTIONS = 4;

    private final Random random;

    public MultipleChoiceQuestionGenerator() {
        this(new Random());
    }

    public MultipleChoiceQuestionGenerator(Random random) {
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Question create(Word word, List<Word> distractors) {
        Objects.requireNonNull(word);
        Objects.requireNonNull(distractors);

        List<String> options = new ArrayList<>();
        options.add(word.getTranslation());
        List<Word> candidates = new ArrayList<>(distractors);
        Collections.shuffle(candidates, random);
        for (Word w : candidates) {
            if (options.size() == OPTIONS) break;
            if (w != null && !options.contains(w.getTranslation())) {
                options.add(w.getTranslation());
            }
        }
        Collections.shuffle(options, random);
        return new Question(word, options, options.indexOf(word.getTranslation()));
    }

    @Override
    public List<Question> createAll(List<Word> words, List<Word> distractors) {
        Objects.requireNonNull(words);
        Objects.requireNonNull(distractors);

        List<Word> shuffled = new ArrayList<>(words);
        Collections.shuffle(shuffled, random);
        List<Question> result = new ArrayList<>(shuffled.size());
        for (Word w : shuffled) {
            result.add(create(w, distractors));
        }
        return Collections.unmodifiableList(result);
    }
}
