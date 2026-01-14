package com.ez.systempilot.diagnosis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ez.systempilot.tools.QueryDatabaseTool;
import com.ez.systempilot.tools.SourceCodeTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.JsonSchemaProperty;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiDoctorService {

    // 协调 Prompt + 工具调用，生成结构化 AI 诊断
    private static final Logger log = LoggerFactory.getLogger(AiDoctorService.class);

    private final ChatLanguageModel chatModel;
    private final ObjectMapper objectMapper;
    private final String systemPrompt;
    private final boolean forceFallback;
    private final String apiKey;
    private final SourceCodeTool sourceCodeTool;
    private final QueryDatabaseTool queryDatabaseTool;
    private final java.util.List<ToolSpecification> toolSpecifications;

    public AiDoctorService(ChatLanguageModel chatModel,
            ObjectMapper objectMapper,
            @Value("${systempilot.ai.system-prompt:你是一个Java系统诊断专家。必须使用可用工具(优先 readSourceCode，再 queryDatabase)，并输出 JSON（仅 JSON，不要多余文本）。字段包含 summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt。}") String systemPrompt,
            @Value("${systempilot.ai.force-fallback:false}") boolean forceFallback,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            SourceCodeTool sourceCodeTool,
            QueryDatabaseTool queryDatabaseTool) {
        this.chatModel = chatModel;
        this.objectMapper = objectMapper;
        this.systemPrompt = systemPrompt;
        this.forceFallback = forceFallback;
        this.apiKey = apiKey;
        this.sourceCodeTool = sourceCodeTool;
        this.queryDatabaseTool = queryDatabaseTool;
        this.toolSpecifications = buildToolSpecifications();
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
                    countLines(context.filteredStack()),
                    truncate(userPrompt, 300), "readSourceCode,queryDatabase");
            long start = System.currentTimeMillis();
            String content = invokeWithTools(userPrompt);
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
                        countLines(parsed.rawStack()));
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

    private String invokeWithTools(String userPrompt) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        messages.add(new UserMessage(userPrompt));
        Response<AiMessage> response = chatModel.generate(messages, toolSpecifications);
        AiMessage aiMessage = response.content();
        if (aiMessage != null) {
            messages.add(aiMessage);
        }
        if (aiMessage != null && aiMessage.hasToolExecutionRequests()) {
            List<ToolExecutionRequest> requests = aiMessage.toolExecutionRequests();
            messages.addAll(executeTools(requests));
            response = chatModel.generate(messages, toolSpecifications);
            aiMessage = response.content();
        }
        return aiMessage == null ? null : aiMessage.text();
    }

    private List<ChatMessage> executeTools(List<ToolExecutionRequest> requests) {
        List<ChatMessage> resultMessages = new ArrayList<>();
        Map<String, ToolHandler> handlers = buildToolHandlers();
        for (ToolExecutionRequest request : requests) {
            String output = "Unsupported tool: " + request.name();
            ToolHandler handler = handlers.get(request.name());
            if (handler != null) {
                try {
                    output = handler.apply(request.arguments());
                } catch (Exception e) {
                    output = "Tool execution failed: " + e.getMessage();
                }
            }
            resultMessages.add(ToolExecutionResultMessage.from(request, output));
        }
        return resultMessages;
    }

    private Map<String, ToolHandler> buildToolHandlers() {
        Map<String, ToolHandler> handlers = new HashMap<>();
        handlers.put("readSourceCode", args -> {
            com.ez.systempilot.tools.SourceRequest request = objectMapper.readValue(args,
                    com.ez.systempilot.tools.SourceRequest.class);
            return sourceCodeTool.readSourceCode(request);
        });
        handlers.put("queryDatabase", args -> {
            com.ez.systempilot.tools.SqlRequest sqlRequest = objectMapper.readValue(args,
                    com.ez.systempilot.tools.SqlRequest.class);
            return objectMapper.writeValueAsString(queryDatabaseTool.queryDatabase(sqlRequest));
        });
        return handlers;
    }

    private List<ToolSpecification> buildToolSpecifications() {
        List<ToolSpecification> specs = new ArrayList<>();
        specs.add(ToolSpecification.builder()
                .name("readSourceCode")
                .description("根据类名和行号读取源码上下文，用于异常定位")
                .addParameter("className", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("Java类全名，如 com.example.Demo"))
                .addParameter("lineNumber", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("目标行号，从1开始"))
                .addOptionalParameter("contextSize", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("上下文行数，可选"))
                .build());
        specs.add(ToolSpecification.builder()
                .name("queryDatabase")
                .description("执行只读SQL查询，自动追加LIMIT防止过量返回")
                .addParameter("sql", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("必须以 SELECT 开头的只读 SQL"))
                .build());
        return specs;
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

    private long countLines(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return text.split("\\R", -1).length;
    }

    private AiDiagnosisResult tryParse(String content, String rawStack) {
        if (content == null || content.trim().isEmpty()) {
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
        String template = "请输出JSON，字段: summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt。%n"
                + "异常类型: %s%n"
                + "异常信息: %s%n"
                + "过滤堆栈:%n"
                + "%s";
        return String.format(template, context.exceptionType(), context.message(), context.filteredStack());
    }

    @FunctionalInterface
    private interface ToolHandler {
        String apply(String arguments) throws Exception;
    }
}
