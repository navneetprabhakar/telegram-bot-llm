package com.example.telegrambotllm.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TelegramBotService extends TelegramLongPollingBot {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotService.class);
    private final Set<Long> knownUsers = ConcurrentHashMap.newKeySet();

    @Value("${telegram.bot.username}")
    private String botUsername;

    private final String botToken;
    private final LlmService llmService;
    private final ProposalService proposalService;

    public TelegramBotService(LlmService llmService, ProposalService proposalService,
            @Value("${telegram.bot.token}") String botToken) {
        super(botToken);
        this.llmService = llmService;
        this.proposalService = proposalService;
        this.botToken = botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String userName = update.getMessage().getFrom().getFirstName();

            logger.info("Received message: {} from chat: {} (User: {})", messageText, chatId, userName);

            // Handle commands
            if (messageText.startsWith("/approve ")) {
                handleApprove(chatId, messageText.substring(9).trim());
                return;
            } else if (messageText.startsWith("/reject ")) {
                handleReject(chatId, messageText.substring(8).trim());
                return;
            }

            // Send welcome message if user is new
            if (knownUsers.add(chatId)) {
                String welcomeText = "Welcome " + (userName != null ? userName : "User")
                        + "! I am your AI assistant. How can I help you today?";
                sendMessage(chatId, welcomeText);
                logger.info("Sent welcome message to new user: {}", chatId);
            }

            // Generate response using LLM
            String response = llmService.generateResponse(chatId, messageText);

            // Send response back to Telegram
            sendMessage(chatId, response);
        }
    }

    private void handleApprove(long chatId, String proposalId) {
        try {
            boolean success = proposalService.approveProposal(proposalId);
            if (success) {
                sendMessage(chatId, "✅ Proposal " + proposalId + " approved and file saved.");
            } else {
                sendMessage(chatId, "❌ Proposal " + proposalId + " not found or already processed.");
            }
        } catch (Exception e) {
            logger.error("Error approving proposal", e);
            sendMessage(chatId, "❌ Error saving file: " + e.getMessage());
        }
    }

    private void handleReject(long chatId, String proposalId) {
        proposalService.rejectProposal(proposalId);
        sendMessage(chatId, "🚫 Proposal " + proposalId + " rejected.");
    }

    private void sendMessage(long chatId, String text) {
        if (text == null || text.isEmpty()) {
            return;
        }

        final int MAX_LENGTH = 4096;
        int length = text.length();

        for (int i = 0; i < length; i += MAX_LENGTH) {
            String chunk = text.substring(i, Math.min(length, i + MAX_LENGTH));
            SendMessage message = new SendMessage();
            message.setChatId(String.valueOf(chatId));
            message.setText(chunk);
            message.setParseMode("Markdown");
            try {
                execute(message);
            } catch (TelegramApiException e) {
                // If markdown parsing fails, try sending as plain text
                message.setParseMode(null);
                try {
                    execute(message);
                } catch (TelegramApiException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }
}
