package wordbot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class User {
    private static final int MAX_HISTORY = 20;

    private final long id;
    private final Map<String, Integer> passedBlocks = new HashMap<>();
    private final List<TestResult> history = new ArrayList<>();

    public User(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public int getPassedBlocks(Topic topic) {
        Objects.requireNonNull(topic);
        return passedBlocks.getOrDefault(topic.getName(), 0);
    }

    public int getOpenedBlocks(Topic topic) {
        return Math.min(getPassedBlocks(topic) + 1, topic.getBlockCount());
    }

    public int getOpenedWords(Topic topic) {
        return topic.getWordsUpTo(getOpenedBlocks(topic)).size();
    }

    public boolean isTopicCompleted(Topic topic) {
        return getPassedBlocks(topic) >= topic.getBlockCount();
    }

    public boolean passBlock(Topic topic, int blockNumber) {
        if (isTopicCompleted(topic) || blockNumber != getOpenedBlocks(topic)) {
            return false;
        }
        passedBlocks.merge(topic.getName(), 1, Integer::sum);
        return true;
    }

    public void unlockAll(List<Topic> topics) {
        for (Topic t : topics) {
            passedBlocks.put(t.getName(), Math.max(getPassedBlocks(t), t.getBlockCount() - 1));
        }
    }

    public void setPassedBlocks(String topicName, int count) {
        if (topicName == null || topicName.isBlank() || count < 0) {
            throw new IllegalArgumentException();
        }
        passedBlocks.put(topicName, count);
    }

    public Map<String, Integer> getPassedBlocksMap() {
        return Collections.unmodifiableMap(passedBlocks);
    }

    public void addResult(TestResult result) {
        Objects.requireNonNull(result);
        history.add(result);
        while (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
    }

    public List<TestResult> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
