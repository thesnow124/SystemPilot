package com.ez.systempilot.diagnosis;

import com.ez.systempilot.tools.QueryDatabaseTool;
import com.ez.systempilot.tools.SourceCodeTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiDoctorService {

    private static final Logger log = LoggerFactory.getLogger(AiDoctorService.class);

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final String systemPrompt;
    private final boolean forceFallback;
    private final SourceCodeTool sourceCodeTool;
    private final QueryDatabaseTool queryDatabaseTool;

    public AiDoctorService(ChatClient chatClient,
            ObjectMapper objectMapper,
            @Value("${systempilot.ai.system-prompt:你是一个Java系统诊断专家。请先审阅堆栈，再按需读取源码、查询数据库，最后输出JSON诊断结果。字段包含 summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt。}") String systemPrompt,
            @Value("${systempilot.ai.force-fallback:false}") boolean forceFallback,
            SourceCodeTool sourceCodeTool,
            QueryDatabaseTool queryDatabaseTool) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
        this.systemPrompt = systemPrompt;
        this.forceFallback = forceFallback;
        this.sourceCodeTool = sourceCodeTool;
        this.queryDatabaseTool = queryDatabaseTool;
    }

    public AiDiagnosisResult diagnose(DiagnosisContext context) {
        if (forceFallback) {
            log.info("AI diagnosis skipped by force-fallback, exceptionType={}, top={}#{}", context.exceptionType(),
                    context.topClassName(), context.topLineNumber());
            return AiDiagnosisResult.fallback(context.filteredStack(), "AI已禁用");
        }
        try {
            String codeExcerpt = fetchCodeExcerpt(context);
            String userPrompt = buildUserPrompt(context);
            log.info("AI diagnosis start: exceptionType={}, top={}#{}, stackLines={}, promptLength={}",
                    context.exceptionType(), context.topClassName(), context.topLineNumber(),
                    context.filteredStack() == null ? 0 : context.filteredStack().lines().count(), userPrompt.length());
            long start = System.currentTimeMillis();
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            long costMs = System.currentTimeMillis() - start;
            AiDiagnosisResult parsed = tryParse(content, context.filteredStack());
            if (parsed == null) {
                log.warn("AI response unparsable, cost={}ms, content={}", costMs, content);
                return AiDiagnosisResult.fallback(context.filteredStack(), "AI响应不可解析");
            }
            if (parsed.codeExcerpt() == null && codeExcerpt != null) {
                parsed = new AiDiagnosisResult(parsed.summary(), parsed.techRootCause(), parsed.dataEvidence(),
                        parsed.userFriendly(), parsed.suggestion(), parsed.rawStack(), codeExcerpt);
            }
            log.info("AI diagnosis success, cost={}ms, summary={}, tech={}", costMs,
                    truncate(parsed.summary(), 200), truncate(parsed.techRootCause(), 200));
            return parsed;
        } catch (Exception ex) {
            log.warn("AI diagnosis failed: {}", ex.getMessage());
            return AiDiagnosisResult.fallback(context.filteredStack(), "AI调用失败: " + ex.getMessage());
        }
    }

    private String fetchCodeExcerpt(DiagnosisContext context) {
        if (context.topClassName() == null || context.topLineNumber() == null) {
            return null;
        }
        return sourceCodeTool.readSourceCode(
                new com.ez.systempilot.tools.SourceRequest(context.topClassName(), context.topLineNumber(), null));
    }

    private String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "...";
    }

    private AiDiagnosisResult tryParse(String content, String rawStack) {
        if (content == null || content.isBlank()) {
            return null;
        }
        try {
            // allow keys like tech_root_cause by enabling snake-case
            return objectMapper.readValue(content, AiDiagnosisResult.class);
        } catch (Exception ignored) {
            try {
                // If model wraps JSON in markdown fence, strip fences
                String cleaned = content.replaceAll("```json", "").replaceAll("```", "").trim();
                return objectMapper.readValue(cleaned, AiDiagnosisResult.class);
            } catch (Exception ex) {
                return AiDiagnosisResult.fallback(rawStack, "AI响应不可解析");
            }
        }
    }

    private String buildUserPrompt(DiagnosisContext context) {
        return """
                请输出JSON，字段: summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt。
                异常类型: %s
                异常信息: %s
                过滤堆栈:
                %s
                """.formatted(context.exceptionType(), context.message(), context.filteredStack());
    }
}
