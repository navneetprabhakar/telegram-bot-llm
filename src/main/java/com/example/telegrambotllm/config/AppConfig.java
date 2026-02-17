package com.example.telegrambotllm.config;

import com.example.telegrambotllm.memory.BoundedInMemoryChatMemory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultAdvisors(new MessageChatMemoryAdvisor(new BoundedInMemoryChatMemory(50)))
                .defaultFunctions("writeCode")
                .build();
    }
}
