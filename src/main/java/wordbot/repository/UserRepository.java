package wordbot.repository;

import wordbot.model.User;

public interface UserRepository {
    User get(long id);

    void reset(long id);

    void save(long userId);
}
