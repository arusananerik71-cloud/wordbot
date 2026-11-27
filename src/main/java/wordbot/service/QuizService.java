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
    private final QuestionFactory factory;
    private final Map<Long, Quiz> active = new HashMap<>();

    public QuizService(WordRepository words) {
        this.words = words;
        this.factory = new QuestionFactory(words.getAllWords());
    }

    public Quiz getActive(long userId) { return active.get(userId); }
    public void cancel(long userId) { active.remove(userId); }

    /** Тест текущего (последнего открытого) блока: по всем открытым словам темы. */
    public BlockQuiz startBlockQuiz(User user, Topic topic) {
        int opened = user.getOpenedBlocks(topic);
        List<Question> questions = factory.createAll(topic.getWordsUpTo(opened));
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
            questions.addAll(factory.createAll(opened.subList(0, Math.min(GENERAL_PER_TOPIC, opened.size()))));
        }
        Collections.shuffle(questions);
        GeneralQuiz quiz = new GeneralQuiz(questions);
        active.put(user.getId(), quiz);
        return quiz;
    }

    public MarathonQuiz startMarathon(User user) {
        MarathonQuiz quiz = new MarathonQuiz(factory.createAll(words.getAllWords()));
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
