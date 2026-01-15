package com.ez.systempilot.starter.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.time.Duration;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import com.ez.systempilot.starter.engine.DeepseekChatLanguageModel;

@Configuration
public class AiClientConfig {

    private static final Logger log = LoggerFactory.getLogger(AiClientConfig.class);

    @Bean
    @ConditionalOnMissingBean(ChatLanguageModel.class)
    public ChatLanguageModel chatLanguageModel(SystemPilotStarterProperties properties) {
        SystemPilotStarterProperties.AiProperties ai = properties.getAi();
        if (!StringUtils.hasText(ai.getApiKey())) {
            log.warn("systempilot.starter.ai.api-key is missing, AI calls will be degraded");
        }
        String baseUrl = normalizeBaseUrl(ai.getBaseUrl());
        Duration timeout = parseDuration(ai.getTimeout(), Duration.ofSeconds(60));
        boolean deepseek = isDeepseek(ai.getModel(), baseUrl);
        if (deepseek) {
            return new DeepseekChatLanguageModel(baseUrl, ai.getApiKey(), ai.getModel(), ai.getTemperature(),
                    timeout, ai.isStrictTools(), ai.isParallelToolCalls(), ai.getMaxRetries());
        }
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(ai.getApiKey())
                .modelName(ai.getModel())
                .temperature(ai.getTemperature())
                .timeout(timeout)
                .strictTools(ai.isStrictTools())
                .build();
    }

    private String normalizeBaseUrl(String raw) {
        if (!StringUtils.hasText(raw)) {
            return "https://api.deepseek.com/v1";
        }
        String trimmed = raw.trim();
        if (trimmed.contains("deepseek.com") && !trimmed.matches(".*/v1/?$")) {
            return trimmed.endsWith("/") ? trimmed + "v1" : trimmed + "/v1";
        }
        return trimmed;
    }

    private Duration parseDuration(String value, Duration fallback) {
        if (!StringUtils.hasText(value)) {
            return fallback;
        }
        String trimmed = value.trim();
        try {
            if (trimmed.matches("^\\d+[smh]$")) {
                long num = Long.parseLong(trimmed.substring(0, trimmed.length() - 1));
                char unit = trimmed.charAt(trimmed.length() - 1);
                switch (unit) {
                    case 's':
                        return Duration.ofSeconds(num);
                    case 'm':
                        return Duration.ofMinutes(num);
                    case 'h':
                        return Duration.ofHours(num);
                    default:
                        break;
                }
            }
            return Duration.parse(trimmed);
        } catch (Exception e) {
            log.warn("Failed to parse timeout '{}', using fallback {}", value, fallback);
            return fallback;
        }
    }

    private boolean isDeepseek(String model, String baseUrl) {
        return (StringUtils.hasText(model) && model.toLowerCase(Locale.ROOT).contains("deepseek"))
                || (StringUtils.hasText(baseUrl) && baseUrl.toLowerCase(Locale.ROOT).contains("deepseek"));
    }
}
