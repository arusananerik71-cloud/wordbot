package wordbot.service;

import wordbot.model.Question;
import wordbot.model.Word;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Создаёт вопросы: правильный перевод плюс три случайных неверных варианта. */
public class QuestionFactory {
    private static final int OPTIONS = 4;

    private final List<Word> pool;
    private final Random random = new Random();

    public QuestionFactory(List<Word> pool) { this.pool = pool; }

    /** Вопрос, где неверные варианты берутся из общего списка слов фабрики. */
    public Question create(Word word) {
        return create(word, pool);
    }

    /** Вопрос, где неверные варианты берутся только из переданного списка слов. */
    public Question create(Word word, List<Word> distractors) {
        List<String> options = new ArrayList<>();
        options.add(word.getTranslation());
        List<Word> candidates = new ArrayList<>(distractors);
        Collections.shuffle(candidates, random);
        for (Word w : candidates) {
            if (options.size() == OPTIONS) break;
            if (!options.contains(w.getTranslation())) options.add(w.getTranslation());
        }
        Collections.shuffle(options, random);
        return new Question(word, options, options.indexOf(word.getTranslation()));
    }

    /** Вопросы по всем словам в случайном порядке. */
    public List<Question> createAll(List<Word> words) {
        return createAll(words, pool);
    }

    /** Вопросы по всем словам в случайном порядке; неверные варианты берутся из distractors. */
    public List<Question> createAll(List<Word> words, List<Word> distractors) {
        List<Word> shuffled = new ArrayList<>(words);
        Collections.shuffle(shuffled, random);
        List<Question> result = new ArrayList<>();
        for (Word w : shuffled) result.add(create(w, distractors));
        return result;
    }
}
