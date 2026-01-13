package com.ez.systempilot.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * 基础 AI 客户端装配，使用 LangChain4j 提供的 ChatLanguageModel。
 * 连接信息复用 spring.ai.openai.* 属性，保持与现有配置兼容。
 */
@Configuration
public class AiClientConfig {

    private static final Logger log = LoggerFactory.getLogger(AiClientConfig.class);

    @Bean
    @ConditionalOnMissingBean(ChatLanguageModel.class)
    public ChatLanguageModel chatLanguageModel(
            @Value("${systempilot.ai.api-key:}") String apiKey,
            @Value("${systempilot.ai.base-url:https://api.deepseek.com/v1}") String baseUrl,
            @Value("${systempilot.ai.model:deepseek-chat}") String modelName,
            @Value("${systempilot.ai.temperature:0.2}") double temperature,
            @Value("${systempilot.ai.connection-timeout:10s}") String connectionTimeout,
            @Value("${systempilot.ai.read-timeout:30s}") String readTimeout,
            @Value("${systempilot.ai.strict-tools:true}") boolean strictTools) {
        if (!StringUtils.hasText(apiKey)) {
            log.warn("spring.ai.openai.api-key 未配置，调用 AI 将会触发降级逻辑");
        }
        java.time.Duration timeout = pickTimeout(connectionTimeout, readTimeout);
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .timeout(timeout)
                .strictTools(strictTools)
                .build();
    }

    private java.time.Duration pickTimeout(String conn, String read) {
        java.time.Duration c = parseDuration(conn);
        java.time.Duration r = parseDuration(read);
        if (c == null) {
            return r == null ? java.time.Duration.ofSeconds(30) : r;
        }
        if (r == null) {
            return c;
        }
        return c.compareTo(r) >= 0 ? c : r;
    }

    private java.time.Duration parseDuration(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        try {
            if (trimmed.matches("^\\d+[smh]$")) {
                char unit = trimmed.charAt(trimmed.length() - 1);
                long num = Long.parseLong(trimmed.substring(0, trimmed.length() - 1));
                switch (unit) {
                    case 's':
                        return java.time.Duration.ofSeconds(num);
                    case 'm':
                        return java.time.Duration.ofMinutes(num);
                    case 'h':
                        return java.time.Duration.ofHours(num);
                    default:
                        break;
                }
            }
            return java.time.Duration.parse(trimmed);
        } catch (Exception e) {
            log.warn("无法解析超时配置 '{}', 使用默认值", value);
            return null;
        }
    }
}
