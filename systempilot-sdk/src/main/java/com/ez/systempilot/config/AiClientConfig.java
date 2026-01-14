package com.ez.systempilot.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.util.Locale;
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
        String normalizedBaseUrl = normalizeBaseUrl(baseUrl);
        boolean useStrictTools = allowStrictTools(modelName, normalizedBaseUrl, strictTools);
        boolean isDeepseek = isDeepseek(modelName, normalizedBaseUrl);
        if (isDeepseek) {
            // DeepSeek 强制 tool_choice=required（首次调用），保障函数调用流转
            return new DeepSeekChatModel(normalizedBaseUrl, apiKey, modelName, temperature, timeout, useStrictTools,
                    null, 2);
        }
        return OpenAiChatModel.builder()
                .baseUrl(normalizedBaseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .timeout(timeout)
                .strictTools(useStrictTools)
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

    private String normalizeBaseUrl(String rawBaseUrl) {
        if (!StringUtils.hasText(rawBaseUrl)) {
            return "https://api.deepseek.com/v1";
        }
        String trimmed = rawBaseUrl.trim();
        // DeepSeek 的接口要求路径包含 /v1，缺失会导致工具请求 404
        if (trimmed.contains("deepseek.com") && !trimmed.matches(".*/v1/?$")) {
            return trimmed.endsWith("/") ? trimmed + "v1" : trimmed + "/v1";
        }
        return trimmed;
    }

    private boolean allowStrictTools(String modelName, String baseUrl, boolean strictTools) {
        boolean isDeepseek = isDeepseek(modelName, baseUrl);
        if (isDeepseek && strictTools) {
            // DeepSeek + strictTools 将强制模型走工具调用，避免闲聊式回答
            log.info("检测到 DeepSeek 模型，启用 strictTools 强制函数调用");
        }
        return strictTools;
    }

    private boolean isDeepseek(String modelName, String baseUrl) {
        return (StringUtils.hasText(modelName) && modelName.toLowerCase(Locale.ROOT).contains("deepseek"))
                || (StringUtils.hasText(baseUrl) && baseUrl.toLowerCase(Locale.ROOT).contains("deepseek"));
    }
}
