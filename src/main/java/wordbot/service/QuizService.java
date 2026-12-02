package wordbot.service;

import wordbot.model.Question;
import wordbot.model.Topic;
import wordbot.model.TestResult;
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

/** Создаёт тесты, следит за правилами доступа и засчитывает результаты. */
public class QuizService {
    public static final int GENERAL_BLOCKS_REQUIRED = 2;   // блоков в каждой теме для общего теста
    public static final int GENERAL_PER_TOPIC = 5;         // вопросов из каждой темы

    private final WordRepository words;
    private final QuestionFactory factory = new QuestionFactory();
    private final Map<Long, Quiz> active = new HashMap<>();

    public QuizService(WordRepository words) {
        this.words = words;
    }

    public Quiz getActive(long userId) { return active.get(userId); }
    public void cancel(long userId) { active.remove(userId); }

    /** Тест текущего (последнего открытого) блока: по всем открытым словам темы. */
    public BlockQuiz startBlockQuiz(User user, Topic topic) {
        int opened = user.getOpenedBlocks(topic);
        List<Word> openedWords = topic.getWordsUpTo(opened);
        // Неверные варианты — только из открытых слов этой же темы
        List<Question> questions = factory.createAll(openedWords, openedWords);
        BlockQuiz quiz = new BlockQuiz(topic, opened, questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public boolean isGeneralAvailable(User user) {
        for (Topic t : words.getTopics()) {
            if (user.getOpenedBlocks(t) < Math.min(GENERAL_BLOCKS_REQUIRED, t.getBlockCount())) return false;
        }
        return true;
    }

    public boolean isMarathonAvailable(User user) {
        for (Topic t : words.getTopics()) {
            if (user.getOpenedBlocks(t) < t.getBlockCount()) return false;
        }
        return true;
    }

    public GeneralQuiz startGeneral(User user) {
        List<Question> questions = new ArrayList<>();
        for (Topic t : words.getTopics()) {
            List<Word> opened = new ArrayList<>(t.getWordsUpTo(user.getOpenedBlocks(t)));
            Collections.shuffle(opened);
            List<Word> chosen = opened.subList(0, Math.min(GENERAL_PER_TOPIC, opened.size()));
            // Варианты ответа — из открытых слов той же темы
            questions.addAll(factory.createAll(chosen, t.getWordsUpTo(user.getOpenedBlocks(t))));
        }
        Collections.shuffle(questions);
        GeneralQuiz quiz = new GeneralQuiz(questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public MarathonQuiz startMarathon(User user) {
        List<Question> questions = new ArrayList<>();
        for (Topic t : words.getTopics()) {
            questions.addAll(factory.createAll(t.getAllWords(), t.getAllWords()));
        }
        Collections.shuffle(questions);
        MarathonQuiz quiz = new MarathonQuiz(questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    /** Завершает тест: пишет в историю и, если нужно, открывает следующий блок. */
    public void finish(User user, Quiz quiz) {
        active.remove(user.getId());
        boolean passed = quiz.isPassed();
        user.addResult(new TestResult(quiz.getHistoryLabel(), quiz.getCorrectCount(), quiz.getSize(),
                passed, Instant.now()));
        if (passed && quiz instanceof BlockQuiz bq) {
            user.passBlock(bq.getTopic(), bq.getBlockNumber());
        }
    }
}
