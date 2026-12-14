package wordbot.repository;

import wordbot.model.Topic;
import wordbot.model.Word;

import java.util.List;

public interface WordRepository {
    List<Topic> getTopics();

    Topic getTopic(int index);

    int indexOf(Topic topic);

    List<Word> getAllWords();

    int getTotalWordCount();
}
