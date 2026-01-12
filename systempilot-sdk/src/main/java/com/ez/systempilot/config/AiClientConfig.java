package com.ez.systempilot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 基础 AI 客户端装配，使用 Spring AI 提供的 ChatClient Builder。
 * 连接信息由业务侧配置（如 spring.ai.openai.*），SDK 仅负责注入通用客户端。
 */
@Configuration
public class AiClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
