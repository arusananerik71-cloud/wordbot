package wordbot.quiz;

import wordbot.model.Question;
import wordbot.model.Topic;

import java.util.List;

/** Тест по блоку: включает слова всех открытых блоков, ошибка запрещена. */
public class BlockQuiz extends Quiz {
    private final Topic topic;
    private final int blockNumber;

    public BlockQuiz(Topic topic, int blockNumber, List<Question> questions) {
        super(questions);
        this.topic = topic;
        this.blockNumber = blockNumber;
    }

    public Topic getTopic() { return topic; }
    public int getBlockNumber() { return blockNumber; }

    @Override public String getTitle() { return topic.getTitle() + ", блок " + blockNumber; }
    @Override public String getHistoryLabel() { return "Тест блока " + blockNumber + " · " + topic.getName(); }
    @Override public boolean isStrict() { return true; }
}
