package com.example.telegrambotllm.memory;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BoundedInMemoryChatMemory implements ChatMemory {

    private final Map<String, List<Message>> conversationHistory = new ConcurrentHashMap<>();
    private final int maxMessages;

    public BoundedInMemoryChatMemory(int maxMessages) {
        this.maxMessages = maxMessages;
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        this.conversationHistory.compute(conversationId, (id, currentHistory) -> {
            if (currentHistory == null) {
                currentHistory = new ArrayList<>();
            }
            if (messages != null) {
                currentHistory.addAll(messages);
            }

            // Enforce limit
            while (currentHistory.size() > maxMessages) {
                currentHistory.remove(0);
            }
            return currentHistory;
        });
    }

    @Override
    public List<Message> get(String conversationId, int lastN) {
        List<Message> history = this.conversationHistory.getOrDefault(conversationId, new ArrayList<>());
        if (history.isEmpty()) {
            return new ArrayList<>();
        }

        if (lastN <= 0 || history.size() <= lastN) {
            return new ArrayList<>(history);
        }
        return new ArrayList<>(history.subList(history.size() - lastN, history.size()));
    }

    @Override
    public void clear(String conversationId) {
        this.conversationHistory.remove(conversationId);
    }
}
