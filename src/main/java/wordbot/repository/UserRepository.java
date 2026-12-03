package wordbot.repository;

import wordbot.model.User;

/** Хранилище пользователей и их прогресса. Реализации: файл и база данных. */
public interface UserRepository {
    /** Пользователь по id; если его ещё нет, создаётся новый. */
    User get(long id);

    /** Сбрасывает прогресс пользователя (изменение нужно сохранить через save). */
    void reset(long id);

    /** Сохраняет текущее состояние пользователя. */
    void save(long userId);
}
