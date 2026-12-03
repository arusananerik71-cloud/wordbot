package wordbot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import wordbot.bot.BotController;
import wordbot.bot.WordBot;
import wordbot.repository.Database;
import wordbot.repository.DatabaseSeeder;
import wordbot.repository.PostgresUserRepository;
import wordbot.repository.UserRepository;
import wordbot.repository.WordRepository;
import wordbot.service.QuizService;

public class Main {
    public static void main(String[] args) throws Exception {
        String token = System.getenv("BOT_TOKEN");
        String username = System.getenv("BOT_USERNAME");

        if (token == null || username == null) {
            System.err.println("Задайте переменные окружения BOT_TOKEN и BOT_USERNAME "
                    + "(Run → Edit Configurations → Environment variables)");
            return;
        }

        // База данных: таблицы создаются сами, слова при первом запуске загружаются из words.txt
        Database db = new Database();
        db.initSchema();
        if (DatabaseSeeder.seedIfEmpty(db, WordRepository.parseFile("/words.txt"))) {
            System.out.println("Слова из words.txt загружены в базу данных");
        }

        WordRepository words = WordRepository.fromDatabase(db);
        UserRepository users = new PostgresUserRepository(db);
        BotController controller = new BotController(words, users, new QuizService(words));

        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(new WordBot(token, username, controller));
        System.out.println("Бот запущен. Тем: " + words.getTopics().size() + ", слов: " + words.getTotalWordCount());
    }
}
