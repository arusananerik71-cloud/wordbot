package wordbot.repository;

import wordbot.model.TestResult;
import wordbot.model.User;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/** Хранит пользователей и сохраняет их прогресс в файл (запасной вариант без базы данных). */
public class FileUserRepository implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private final Path file;

    public FileUserRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public User get(long id) {
        return users.computeIfAbsent(id, User::new);
    }

    @Override
    public void reset(long id) {
        users.put(id, new User(id));
    }

    private void load() {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            System.err.println("Не удалось прочитать прогресс: " + e.getMessage());
            return;
        }
        for (String key : p.stringPropertyNames()) {
            try {
                int dot = key.indexOf('.');
                long id = Long.parseLong(key.substring(0, dot));
                String rest = key.substring(dot + 1);
                User user = get(id);
                if (rest.startsWith("passed.")) {
                    user.setPassedBlocks(rest.substring("passed.".length()), Integer.parseInt(p.getProperty(key)));
                } else if (rest.equals("history")) {
                    for (String item : p.getProperty(key).split(";")) {
                        String[] f = item.split("\\|");
                        if (f.length == 5) {
                            user.addResult(new TestResult(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                                    Boolean.parseBoolean(f[3]), Instant.ofEpochSecond(Long.parseLong(f[4]))));
                        }
                    }
                }
            } catch (RuntimeException e) {
                System.err.println("Пропущена повреждённая запись: " + key);
            }
        }
    }

    @Override
    public synchronized void save(long userId) {
        Properties p = new Properties();
        for (User u : users.values()) {
            u.getPassedBlocksMap().forEach((topic, n) -> p.setProperty(u.getId() + ".passed." + topic, String.valueOf(n)));
            StringBuilder sb = new StringBuilder();
            for (TestResult r : u.getHistory()) {
                if (sb.length() > 0) sb.append(';');
                sb.append(r.getLabel()).append('|').append(r.getCorrect()).append('|').append(r.getTotal())
                  .append('|').append(r.isPassed()).append('|').append(r.getTime().getEpochSecond());
            }
            if (sb.length() > 0) p.setProperty(u.getId() + ".history", sb.toString());
        }
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(w, "Прогресс пользователей");
        } catch (IOException e) {
            System.err.println("Не удалось сохранить прогресс: " + e.getMessage());
        }
    }
}
