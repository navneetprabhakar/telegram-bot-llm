package com.example.telegrambotllm.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;

import org.springframework.stereotype.Service;

@Service
public class LlmService {

    private final ChatClient chatClient;

    public LlmService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String generateResponse(long chatId, String userMessage) {
        // Use the chatId as the conversation ID for default memory advisor
        return chatClient.prompt()
                .user(userMessage)
                .advisors(
                        a -> a.param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, String.valueOf(chatId)))
                .call()
                .content();
    }
}
