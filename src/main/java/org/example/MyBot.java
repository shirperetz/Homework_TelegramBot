package org.example;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import java.util.ArrayList;
import java.util.HashMap;

public class MyBot extends TelegramLongPollingBot {
    private final GptClient gpt = new GptClient();

    @Override
    public String getBotUsername() {
        return "poli8_Bot";
    }

    public String getBotToken() {
        return "8426956414:AAHUINASIPzASn2Ch4DWxfFFcsWPM7HdLcA";
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            System.out.println("קיבלתי הודעה: " + text);
        }
    }
}
