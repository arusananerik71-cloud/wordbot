package wordbot.bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class WordBot extends TelegramLongPollingBot {
    private final String username;
    private final BotController controller;

    public WordBot(String token, String username, BotController controller) {
        super(Objects.requireNonNull(token));
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException();
        }
        this.username = username;
        this.controller = Objects.requireNonNull(controller);
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasCallbackQuery()) {
                onCallback(update.getCallbackQuery());
            } else if (update.hasMessage() && update.getMessage().hasText()) {
                long chatId = update.getMessage().getChatId();
                long userId = update.getMessage().getFrom().getId();
                String text = update.getMessage().getText();
                Screen screen = controller.handle(userId, text.startsWith("/") ? text : "menu");
                send(chatId, screen);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onCallback(CallbackQuery query) throws TelegramApiException {
        Screen screen = controller.handle(query.getFrom().getId(), query.getData());
        EditMessageText edit = EditMessageText.builder()
                .chatId(String.valueOf(query.getMessage().getChatId()))
                .messageId(query.getMessage().getMessageId())
                .text(screen.getText())
                .parseMode("HTML")
                .replyMarkup(keyboard(screen))
                .build();
        try {
            execute(edit);
        } catch (TelegramApiException e) {
            if (e.getMessage() == null || !e.getMessage().contains("not modified")) {
                throw e;
            }
        }
        execute(AnswerCallbackQuery.builder().callbackQueryId(query.getId()).build());
    }

    private void send(long chatId, Screen screen) throws TelegramApiException {
        SendMessage message = SendMessage.builder()
                .chatId(String.valueOf(chatId))
                .text(screen.getText())
                .parseMode("HTML")
                .replyMarkup(keyboard(screen))
                .build();
        execute(message);
    }

    private InlineKeyboardMarkup keyboard(Screen screen) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (List<Screen.Button> row : screen.getRows()) {
            List<InlineKeyboardButton> line = new ArrayList<>();
            for (Screen.Button b : row) {
                line.add(InlineKeyboardButton.builder().text(b.getLabel()).callbackData(b.getData()).build());
            }
            rows.add(line);
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }
}
