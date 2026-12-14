package wordbot.quiz;

import wordbot.model.Question;
import wordbot.model.Topic;
import wordbot.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlockQuiz extends AbstractQuiz {
    private final Topic topic;
    private final int topicIndex;
    private final int blockNumber;

    public BlockQuiz(Topic topic, int topicIndex, int blockNumber, List<Question> questions) {
        super(questions);
        this.topic = Objects.requireNonNull(topic);
        if (topicIndex < 0 || blockNumber < 1 || blockNumber > topic.getBlockCount()) {
            throw new IllegalArgumentException();
        }
        this.topicIndex = topicIndex;
        this.blockNumber = blockNumber;
    }

    public Topic getTopic() {
        return topic;
    }

    public int getBlockNumber() {
        return blockNumber;
    }

    @Override
    public String getTitle() {
        return topic.getName() + ", блок " + blockNumber;
    }

    @Override
    public String getHistoryLabel() {
        return "Тест блока " + blockNumber + " · " + topic.getName();
    }

    @Override
    public boolean isStrict() {
        return true;
    }

    @Override
    public String getRetryCommand() {
        return "quiz:" + topicIndex;
    }

    @Override
    public void applyProgress(User user) {
        Objects.requireNonNull(user);
        if (isPassed()) {
            user.passBlock(topic, blockNumber);
        }
    }

    @Override
    public QuizOutcome buildFailureOutcome(String feedback) {
        String text = (feedback == null ? "" : feedback)
                + "Тест блока нужно пройти без ошибок. Он начнётся заново, вопросы перемешаются.\n"
                + "Можно ещё раз посмотреть слова.";
        return new QuizOutcome(text, List.of(
                new QuizOutcome.Action("📖 Посмотреть слова", "learn:" + topicIndex + ":" + blockNumber),
                new QuizOutcome.Action("🔄 Начать заново", getRetryCommand())
        ));
    }

    @Override
    public QuizOutcome buildCompletionOutcome(User user, String feedback) {
        Objects.requireNonNull(user);
        StringBuilder sb = new StringBuilder(feedback == null ? "" : feedback);
        sb.append("🎉 Тест пройден без ошибок: ")
          .append(getCorrectCount()).append(" из ").append(getSize()).append("!\n");

        List<QuizOutcome.Action> actions = new ArrayList<>();
        if (user.isTopicCompleted(topic)) {
            sb.append("Тема «").append(esc(topic.getName())).append("» полностью пройдена!");
        } else {
            int nextBlock = blockNumber + 1;
            sb.append("Открыт блок ").append(nextBlock).append(".");
            actions.add(new QuizOutcome.Action("📖 Учить блок " + nextBlock, "learn:" + topicIndex + ":" + nextBlock));
        }
        actions.add(new QuizOutcome.Action("⬅ К теме", "t:" + topicIndex));
        actions.add(new QuizOutcome.Action("🏠 В меню", "menu"));
        return new QuizOutcome(sb.toString(), actions);
    }
}
