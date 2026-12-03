package wordbot;

import wordbot.bot.BotController;
import wordbot.bot.Screen;
import wordbot.repository.FileUserRepository;
import wordbot.repository.UserRepository;
import wordbot.repository.WordRepository;
import wordbot.service.QuizService;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Запуск без Telegram: тот же бот в консоли. Удобно для показа, если нет интернета или токена.
 * Вводите номер кнопки; команды /start, /menu, /demo, /reset, /stats; q — выход.
 */
public class ConsoleDemo {
    public static void main(String[] args) {
        WordRepository words = new WordRepository("/words.txt");
        UserRepository users = new FileUserRepository(Path.of("progress-console.properties"));
        BotController controller = new BotController(words, users, new QuizService(words));

        Scanner in = new Scanner(System.in);
        Screen screen = controller.handle(1, "/start");
        while (true) {
            print(screen);
            if (!in.hasNextLine()) break;
            String line = in.nextLine().trim();
            if (line.equalsIgnoreCase("q")) break;
            if (line.startsWith("/")) {
                screen = controller.handle(1, line);
                continue;
            }
            List<Screen.Button> buttons = new ArrayList<>();
            screen.getRows().forEach(buttons::addAll);
            try {
                screen = controller.handle(1, buttons.get(Integer.parseInt(line) - 1).getData());
            } catch (RuntimeException e) {
                System.out.println("Введите номер кнопки.");
            }
        }
    }

    private static void print(Screen screen) {
        System.out.println("\n----------------------------------------");
        System.out.println(screen.getText().replaceAll("<[^>]+>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&"));
        int n = 1;
        for (List<Screen.Button> row : screen.getRows()) {
            for (Screen.Button b : row) System.out.println("  [" + n++ + "] " + b.getLabel());
        }
        System.out.print("> ");
    }
}
