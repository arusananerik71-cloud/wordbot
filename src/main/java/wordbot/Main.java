package wordbot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import wordbot.bot.BotController;
import wordbot.bot.WordBot;
import wordbot.repository.FileUserRepository;
import wordbot.repository.UserRepository;
import wordbot.repository.WordRepository;
import wordbot.service.QuizService;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        String token = System.getenv("BOT_TOKEN");
        String username = System.getenv("BOT_USERNAME");

        if (token == null || username == null) {
            System.err.println("Задайте переменные окружения BOT_TOKEN и BOT_USERNAME "
                    + "(Run → Edit Configurations → Environment variables)");
            return;
        }

        WordRepository words = new WordRepository("/words.txt");
        UserRepository users = new FileUserRepository(Path.of("progress.properties"));
        BotController controller = new BotController(words, users, new QuizService(words));

        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(new WordBot(token, username, controller));
        System.out.println("Бот запущен. Тем: " + words.getTopics().size() + ", слов: " + words.getTotalWordCount());
    }
}
