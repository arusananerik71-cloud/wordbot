package wordbot.bot;

import wordbot.model.Block;
import wordbot.model.Question;
import wordbot.model.TestResult;
import wordbot.model.Topic;
import wordbot.model.User;
import wordbot.model.Word;
import wordbot.quiz.BlockQuiz;
import wordbot.quiz.Quiz;
import wordbot.repository.UserRepository;
import wordbot.repository.WordRepository;
import wordbot.service.QuizService;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Вся логика бота: получает нажатие кнопки или команду, возвращает экран.
 * Telegram здесь не используется, поэтому логику можно запускать и в консоли.
 */
public class BotController {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm")
            .withZone(ZoneId.systemDefault());

    private final WordRepository words;
    private final UserRepository users;
    private final QuizService quizzes;

    public BotController(WordRepository words, UserRepository users, QuizService quizzes) {
        this.words = words;
        this.users = users;
        this.quizzes = quizzes;
    }

    public synchronized Screen handle(long userId, String input) {
        User user = users.get(userId);
        Screen screen;
        try {
            screen = route(user, input.trim());
        } catch (RuntimeException e) {
            quizzes.cancel(userId);
            screen = menu(user, "Что-то пошло не так, вернёмся в меню.\n\n");
        }
        users.save();
        return screen;
    }

    private Screen route(User user, String input) {
        String[] p = input.split(":");
        switch (p[0]) {
            case "/start":
                quizzes.cancel(user.getId());
                return menu(user, "Привет! Я помогаю учить английские слова.\n"
                        + "Слова разбиты по темам и открываются блоками по " + Block.SIZE + " штук. "
                        + "Выучи блок, пройди тест без ошибок, и откроется следующий.\n\n");
            case "/menu", "menu":
                quizzes.cancel(user.getId());
                return menu(user, "");
            case "/stats", "stats":
                return stats(user);
            case "/demo":
                user.unlockAll(words.getTopics());
                return menu(user, "🛠 Демо-режим: во всех темах открыты все блоки.\n\n");
            case "/reset":
                users.reset(user.getId());
                quizzes.cancel(user.getId());
                return menu(users.get(user.getId()), "Прогресс сброшен.\n\n");
            case "topics":
                return topics(user);
            case "t":
                return topicScreen(user, Integer.parseInt(p[1]), "");
            case "learn":
                return learn(user, Integer.parseInt(p[1]), Integer.parseInt(p[2]));
            case "quiz":
                return startBlockQuiz(user, Integer.parseInt(p[1]));
            case "gen":
                return startGeneral(user);
            case "mar":
                return startMarathon(user);
            case "ans":
                return answer(user, Integer.parseInt(p[1]), Integer.parseInt(p[2]));
            default:
                return menu(user, "Выберите действие кнопкой.\n\n");
        }
    }

    // ---------- Меню и темы ----------

    private Screen menu(User user, String intro) {
        return new Screen(intro + "<b>Главное меню</b>")
                .row("📚 Темы", "topics")
                .row((quizzes.isGeneralAvailable(user) ? "🎯" : "🔒") + " Общий тест", "gen")
                .row((quizzes.isMarathonAvailable(user) ? "🏃" : "🔒") + " Марафон", "mar")
                .row("📊 Статистика", "stats");
    }

    private Screen topics(User user) {
        Screen s = new Screen("<b>Выберите тему</b>");
        List<Topic> list = words.getTopics();
        for (int i = 0; i < list.size(); i++) {
            Topic t = list.get(i);
            String mark = user.isTopicCompleted(t) ? " ✅" : "";
            s.row(t.getTitle() + " (" + user.getOpenedWords(t) + "/" + t.getWordCount() + ")" + mark, "t:" + i);
        }
        return s.row("⬅ В меню", "menu");
    }

    private Screen topicScreen(User user, int idx, String intro) {
        Topic t = words.getTopic(idx);
        int opened = user.getOpenedBlocks(t);
        StringBuilder text = new StringBuilder(intro);
        text.append("<b>").append(t.getTitle()).append("</b>\n")
            .append("Открыто слов: ").append(user.getOpenedWords(t)).append(" из ").append(t.getWordCount()).append('\n')
            .append("Блоков с пройденным тестом: ").append(user.getPassedBlocks(t)).append(" из ").append(t.getBlockCount());
        Screen s = new Screen(text.toString());
        if (user.isTopicCompleted(t)) {
            text.append("\n🎉 Тема пройдена!");
            s = new Screen(text.toString());
        } else {
            s.row("📖 Учить блок " + opened, "learn:" + idx + ":" + opened);
            int questions = t.getWordsUpTo(opened).size();
            s.row("📝 Тест блока " + opened + " (" + questions + " вопр.)", "quiz:" + idx);
        }
        for (int k = 1; k <= opened; k++) {
            boolean isCurrentUnfinished = !user.isTopicCompleted(t) && k == opened;
            if (!isCurrentUnfinished) s.row("🔁 Повторить блок " + k, "learn:" + idx + ":" + k);
        }
        return s.row("⬅ К темам", "topics");
    }

    private Screen learn(User user, int idx, int k) {
        Topic t = words.getTopic(idx);
        if (k < 1 || k > user.getOpenedBlocks(t)) return topicScreen(user, idx, "🔒 Этот блок ещё закрыт.\n\n");
        StringBuilder sb = new StringBuilder("<b>" + esc(t.getTitle()) + ", блок " + k + "</b>\n\n");
        int n = 1;
        for (Word w : t.getBlock(k).getWords()) {
            sb.append(n++).append(". <b>").append(esc(w.getForeign())).append("</b> — ").append(esc(w.getTranslation())).append('\n');
        }
        Screen s = new Screen(sb.toString());
        if (!user.isTopicCompleted(t) && k == user.getOpenedBlocks(t)) {
            s.row("📝 Пройти тест", "quiz:" + idx);
        }
        return s.row("⬅ К теме", "t:" + idx);
    }

    // ---------- Тесты ----------

    private Screen startBlockQuiz(User user, int idx) {
        Topic t = words.getTopic(idx);
        if (user.isTopicCompleted(t)) return topicScreen(user, idx, "");
        return questionScreen(quizzes.startBlockQuiz(user, t), "");
    }

    private Screen startGeneral(User user) {
        if (!quizzes.isGeneralAvailable(user)) {
            return new Screen("🔒 Общий тест откроется, когда в каждой теме будет открыто минимум "
                    + QuizService.GENERAL_BLOCKS_REQUIRED + " блока (то есть пройден тест первого блока).")
                    .row("📚 К темам", "topics").row("⬅ В меню", "menu");
        }
        return questionScreen(quizzes.startGeneral(user), "");
    }

    private Screen startMarathon(User user) {
        if (!quizzes.isMarathonAvailable(user)) {
            return new Screen("🔒 Марафон откроется, когда во всех темах будут открыты все слова.")
                    .row("📚 К темам", "topics").row("⬅ В меню", "menu");
        }
        return questionScreen(quizzes.startMarathon(user), "");
    }

    private Screen questionScreen(Quiz quiz, String prefix) {
        Question q = quiz.getCurrentQuestion();
        Screen s = new Screen(prefix + "<b>" + esc(quiz.getTitle()) + "</b>\nВопрос " + quiz.getNumber() + " из "
                + quiz.getSize() + "\n\nКак переводится: <b>" + esc(q.getWord().getForeign()) + "</b>?");
        List<String> options = q.getOptions();
        for (int i = 0; i < options.size(); i++) {
            s.row(options.get(i), "ans:" + quiz.getNumber() + ":" + i);
        }
        return s.row("✖ Выйти из теста", "menu");
    }

    private Screen answer(User user, int number, int option) {
        Quiz quiz = quizzes.getActive(user.getId());
        if (quiz == null) return menu(user, "Этот тест уже завершён.\n\n");
        if (number != quiz.getNumber()) return questionScreen(quiz, ""); // устаревшая кнопка

        Question q = quiz.getCurrentQuestion();
        boolean ok = quiz.answer(option);
        String feedback = ok ? "✅ Верно!\n\n"
                : "❌ Неверно: <b>" + esc(q.getWord().getForeign()) + "</b> — " + esc(q.getCorrectAnswer()) + "\n\n";

        if (!ok && quiz.isStrict()) {
            BlockQuiz bq = (BlockQuiz) quiz;
            quizzes.finish(user, quiz);
            int idx = words.indexOf(bq.getTopic());
            return new Screen(feedback + "Тест блока нужно пройти без ошибок. Он начнётся заново, вопросы перемешаются.\n"
                    + "Можно ещё раз посмотреть слова.")
                    .row("📖 Посмотреть слова", "learn:" + idx + ":" + bq.getBlockNumber())
                    .row("🔄 Начать заново", "quiz:" + idx);
        }
        if (quiz.isFinished()) return result(user, quiz, feedback);
        return questionScreen(quiz, feedback);
    }

    private Screen result(User user, Quiz quiz, String feedback) {
        int percent = quiz.getCorrectCount() * 100 / quiz.getSize();
        StringBuilder sb = new StringBuilder(feedback);
        if (quiz instanceof BlockQuiz bq) {
            Topic t = bq.getTopic();
            int before = user.getOpenedBlocks(t);
            quizzes.finish(user, quiz);
            int idx = words.indexOf(t);
            sb.append("🎉 Тест пройден без ошибок: ").append(quiz.getCorrectCount()).append(" из ").append(quiz.getSize()).append("!\n");
            if (user.isTopicCompleted(t)) sb.append("Тема «").append(esc(t.getName())).append("» полностью пройдена!");
            else sb.append("Открыт блок ").append(before + 1).append(".");
            Screen s = new Screen(sb.toString());
            if (!user.isTopicCompleted(t)) s.row("📖 Учить блок " + (before + 1), "learn:" + idx + ":" + (before + 1));
            return s.row("⬅ К теме", "t:" + idx).row("🏠 В меню", "menu");
        }
        quizzes.finish(user, quiz);
        sb.append("<b>Результат: ").append(quiz.getCorrectCount()).append(" из ").append(quiz.getSize())
          .append(" (").append(percent).append("%)</b>");
        if (!quiz.getMistakes().isEmpty()) {
            sb.append("\n\nОшибки:\n");
            int shown = 0;
            for (Question m : quiz.getMistakes()) {
                if (shown++ == 10) { sb.append("…и ещё ").append(quiz.getMistakes().size() - 10); break; }
                sb.append("• ").append(esc(m.getWord().getForeign())).append(" — ").append(esc(m.getCorrectAnswer())).append('\n');
            }
        }
        String again = quiz.getHistoryLabel().startsWith("Марафон") ? "mar" : "gen";
        return new Screen(sb.toString()).row("🔄 Ещё раз", again).row("🏠 В меню", "menu");
    }

    // ---------- Статистика ----------

    private Screen stats(User user) {
        int opened = 0;
        StringBuilder sb = new StringBuilder("<b>📊 Статистика</b>\n\n");
        StringBuilder perTopic = new StringBuilder();
        for (Topic t : words.getTopics()) {
            opened += user.getOpenedWords(t);
            perTopic.append(t.getTitle()).append(": открыто ").append(user.getOpenedWords(t)).append(" из ")
                    .append(t.getWordCount()).append(", блоков пройдено ").append(user.getPassedBlocks(t))
                    .append(" из ").append(t.getBlockCount()).append('\n');
        }
        int total = words.getTotalWordCount();
        sb.append("Общий прогресс: <b>").append(total == 0 ? 0 : opened * 100 / total).append("%</b> (")
          .append(opened).append(" из ").append(total).append(" слов открыто)\n\n").append(esc(perTopic.toString()));
        sb.append("\n<b>Последние тесты:</b>\n");
        List<TestResult> history = user.getHistory();
        if (history.isEmpty()) sb.append("пока нет\n");
        for (int i = history.size() - 1; i >= Math.max(0, history.size() - 5); i--) {
            TestResult r = history.get(i);
            sb.append("• ").append(TIME.format(r.getTime())).append(" — ").append(esc(r.getLabel())).append(": ")
              .append(r.getCorrect()).append("/").append(r.getTotal()).append(r.isPassed() ? " ✅" : " ❌").append('\n');
        }
        return new Screen(sb.toString()).row("⬅ В меню", "menu");
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
