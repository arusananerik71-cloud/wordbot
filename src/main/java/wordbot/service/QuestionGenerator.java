package wordbot.service;

import wordbot.model.Question;
import wordbot.model.Word;

import java.util.List;

public interface QuestionGenerator {
    Question create(Word word, List<Word> distractors);

    List<Question> createAll(List<Word> words, List<Word> distractors);
}
