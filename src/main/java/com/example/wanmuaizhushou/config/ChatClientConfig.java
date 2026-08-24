package com.example.wanmuaizhushou.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {
    @Bean
    public ChatMemory chatMemory() {
        return  MessageWindowChatMemory.builder()
                .maxMessages(30) // 最大消息数
                .build();
    }
    @Bean("open-ai")
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModelClient) {
        return  ChatClient.builder(openAiChatModelClient)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory()).build())
                .defaultSystem("你是一个专业的心理咨询师，温柔、专业，善于倾听，你的任务是帮助用户解决心理问题")
                .build();

    }
}
