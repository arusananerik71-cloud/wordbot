package wordbot.service;

import wordbot.model.Question;
import wordbot.model.TestResult;
import wordbot.model.Topic;
import wordbot.model.User;
import wordbot.model.Word;
import wordbot.quiz.BlockQuiz;
import wordbot.quiz.GeneralQuiz;
import wordbot.quiz.MarathonQuiz;
import wordbot.quiz.Quiz;
import wordbot.repository.WordRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class QuizService {
    public static final int GENERAL_BLOCKS_REQUIRED = 2;
    public static final int GENERAL_PER_TOPIC = 5;

    private final WordRepository words;
    private final QuestionGenerator questionGenerator;
    private final Map<Long, Quiz> active = new HashMap<>();

    public QuizService(WordRepository words) {
        this(words, new MultipleChoiceQuestionGenerator());
    }

    public QuizService(WordRepository words, QuestionGenerator questionGenerator) {
        this.words = Objects.requireNonNull(words);
        this.questionGenerator = Objects.requireNonNull(questionGenerator);
    }

    public Quiz getActive(long userId) {
        return active.get(userId);
    }

    public void cancel(long userId) {
        active.remove(userId);
    }

    public Quiz startBlockQuiz(User user, Topic topic) {
        int topicIndex = words.indexOf(topic);
        if (topicIndex < 0) {
            throw new IllegalArgumentException();
        }
        int opened = user.getOpenedBlocks(topic);
        List<Word> openedWords = topic.getWordsUpTo(opened);
        List<Question> questions = questionGenerator.createAll(openedWords, openedWords);
        Quiz quiz = new BlockQuiz(topic, topicIndex, opened, questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public boolean isGeneralAvailable(User user) {
        for (Topic t : words.getTopics()) {
            if (user.getOpenedBlocks(t) < Math.min(GENERAL_BLOCKS_REQUIRED, t.getBlockCount())) {
                return false;
            }
        }
        return true;
    }

    public boolean isMarathonAvailable(User user) {
        for (Topic t : words.getTopics()) {
            if (user.getOpenedBlocks(t) < t.getBlockCount()) {
                return false;
            }
        }
        return true;
    }

    public Quiz startGeneral(User user) {
        List<Question> questions = new ArrayList<>();
        for (Topic t : words.getTopics()) {
            List<Word> opened = new ArrayList<>(t.getWordsUpTo(user.getOpenedBlocks(t)));
            Collections.shuffle(opened);
            List<Word> chosen = opened.subList(0, Math.min(GENERAL_PER_TOPIC, opened.size()));
            questions.addAll(questionGenerator.createAll(chosen, t.getWordsUpTo(user.getOpenedBlocks(t))));
        }
        Collections.shuffle(questions);
        Quiz quiz = new GeneralQuiz(questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public Quiz startMarathon(User user) {
        List<Question> questions = new ArrayList<>();
        for (Topic t : words.getTopics()) {
            questions.addAll(questionGenerator.createAll(t.getAllWords(), t.getAllWords()));
        }
        Collections.shuffle(questions);
        Quiz quiz = new MarathonQuiz(questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public void finish(User user, Quiz quiz) {
        active.remove(user.getId());
        user.addResult(new TestResult(
                quiz.getHistoryLabel(),
                quiz.getCorrectCount(),
                quiz.getSize(),
                quiz.isPassed(),
                Instant.now()
        ));
        quiz.applyProgress(user);
    }
}
