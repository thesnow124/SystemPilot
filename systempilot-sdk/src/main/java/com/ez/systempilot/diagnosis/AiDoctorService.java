package com.ez.systempilot.diagnosis;

import com.ez.systempilot.tools.SourceCodeTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiDoctorService {

    // 协调 Prompt + 工具调用，生成结构化 AI 诊断
    private static final Logger log = LoggerFactory.getLogger(AiDoctorService.class);

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final String systemPrompt;
    private final boolean forceFallback;
    private final String apiKey;
    private final SourceCodeTool sourceCodeTool;

    public AiDoctorService(ChatClient chatClient,
            ObjectMapper objectMapper,
            @Value("${systempilot.ai.system-prompt:你是一个Java系统诊断专家。请先审阅堆栈，再按需读取源码、查询数据库，最后输出JSON诊断结果。字段包含 summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt。}") String systemPrompt,
            @Value("${systempilot.ai.force-fallback:false}") boolean forceFallback,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            SourceCodeTool sourceCodeTool) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
        this.systemPrompt = systemPrompt;
        this.forceFallback = forceFallback;
        this.apiKey = apiKey;
        this.sourceCodeTool = sourceCodeTool;
    }

    public AiDiagnosisResult diagnose(DiagnosisContext context) {
//        if (forceFallback || !StringUtils.hasText(apiKey)) {
//            log.info("AI诊断已被关闭或缺少apiKey，跳过调用，exceptionType={}, top={}#{}", context.exceptionType(),
//                    context.topClassName(), context.topLineNumber());
//            return AiDiagnosisResult.fallback(context.filteredStack(), "AI已禁用或缺少apiKey");
//        }
        try {
            // 先尝试读取堆栈首帧对应的源码，便于模型定位
            String codeExcerpt = fetchCodeExcerpt(context);
            if (codeExcerpt != null) {
                log.info("已准备代码片段供AI使用: class={}#{}, 字符数={}", context.topClassName(),
                        context.topLineNumber(), codeExcerpt.length());
            }
            // 构造用户消息，附带过滤后的堆栈信息
            String userPrompt = buildUserPrompt(context);
            log.info("开始AI诊断: exceptionType={}, top={}#{}, stack行数={}, prompt预览={}, 函数列表={}",
                    context.exceptionType(), context.topClassName(), context.topLineNumber(),
                    context.filteredStack() == null ? 0 : context.filteredStack().lines().count(),
                    truncate(userPrompt, 300), "readSourceCode,queryDatabase");
            long start = System.currentTimeMillis();
            // 调用模型，并允许函数调用 readSourceCode/queryDatabase
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .functions("readSourceCode", "queryDatabase")
                    .call()
                    .content();
            long costMs = System.currentTimeMillis() - start;
            log.info("AI原始响应 ({} 字符): {}", content == null ? 0 : content.length(), truncate(content, 400));
            AiDiagnosisResult parsed = tryParse(content, context.filteredStack());
            if (parsed == null) {
                log.warn("AI响应为空或解析失败, 耗时={}ms", costMs);
                return AiDiagnosisResult.fallback(context.filteredStack(), "AI响应不可解析");
            }
            if (parsed.codeExcerpt() == null && codeExcerpt != null) {
                parsed = new AiDiagnosisResult(parsed.summary(), parsed.techRootCause(), parsed.dataEvidence(),
                        parsed.userFriendly(), parsed.suggestion(), parsed.rawStack(), codeExcerpt);
            }
            if ("AI诊断暂不可用".equals(parsed.summary())) {
                log.warn("AI诊断触发降级, 耗时={}ms, 原因={}, 原始堆栈行数={}", costMs,
                        truncate(parsed.techRootCause(), 200),
                        parsed.rawStack() == null ? 0 : parsed.rawStack().lines().count());
            } else {
                log.info("AI诊断成功, 耗时={}ms, summary={}, tech={}, evidence={}", costMs,
                        truncate(parsed.summary(), 200), truncate(parsed.techRootCause(), 200),
                        truncate(parsed.dataEvidence(), 200));
            }
            return parsed;
        } catch (Exception ex) {
            log.warn("AI诊断调用异常", ex);
            return AiDiagnosisResult.fallback(context.filteredStack(), "AI调用失败: " + ex.getMessage());
        }
    }

    // 根据堆栈首帧读取源码片段，辅助模型定位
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
