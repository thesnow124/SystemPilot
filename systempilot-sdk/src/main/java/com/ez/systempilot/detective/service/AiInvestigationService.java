package com.ez.systempilot.detective.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.ez.systempilot.detective.config.SchemaCacheLoader;
import com.ez.systempilot.detective.model.InvestigationDecision;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.tools.FileListRequest;
import com.ez.systempilot.detective.tools.FileListTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiInvestigationService {

    private static final Logger log = LoggerFactory.getLogger(AiInvestigationService.class);

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;
    private final SchemaCacheLoader schemaCacheLoader;
    private final FileListTool fileListTool;
    private final String systemPrompt;
    private final List<String> functionList;
    private final boolean forceFallback;
    private final String apiKey;

    public AiInvestigationService(ChatClient chatClient,
            ObjectMapper objectMapper,
            SchemaCacheLoader schemaCacheLoader,
            FileListTool fileListTool,
            @Value("${systempilot.ai.force-fallback:false}") boolean forceFallback,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            @Value("${systempilot.detective.ai.system-prompt:You are a Senior Backend Detective Agent. Use tools to gather evidence.}") String systemPrompt,
            @Value("${systempilot.detective.ai.functions:readAppLogs,executeSqlQuery,readJavaCode,searchCodeBase,listProjectFiles,readProjectDocs}") String functions) {
        this.chatClient = chatClient;
        this.objectMapper = objectMapper;
        this.schemaCacheLoader = schemaCacheLoader;
        this.fileListTool = fileListTool;
        this.systemPrompt = systemPrompt;
        this.functionList = parseFunctions(functions);
        this.forceFallback = forceFallback;
        this.apiKey = apiKey;
    }

    public InvestigationResult investigate(String requestId, InvestigationRequest request) {
//        if (forceFallback || !StringUtils.hasText(apiKey)) {
//            log.info("AI调查已关闭或缺少apiKey，直接降级，forceFallback={}, hasKey={}", forceFallback,
//                    StringUtils.hasText(apiKey));
//            return fallback("AI已禁用或缺少apiKey", request.traceId());
//        }
        if (functionList.isEmpty()) {
            log.warn("AI调查未配置可用函数列表，直接降级");
            return fallback("未配置可用函数", request.traceId());
        }
        String userPrompt = buildUserPrompt(requestId, request);
        log.info("启动调查: requestId={}, functions={}", requestId, functionList);
        try {
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .functions(functionList.toArray(String[]::new))
                    .call()
                    .content();
            log.info("AI调查响应长度={}", content == null ? 0 : content.length());
            InvestigationResult parsed = tryParse(content, request.traceId());
            return parsed != null ? parsed : fallback("AI response empty", request.traceId());
        } catch (Exception ex) {
            log.warn("AI调查调用失败: {}", ex.getMessage());
            return fallback("AI call failed: " + ex.getMessage(), request.traceId());
        }
    }

    private InvestigationResult tryParse(String content, String rawTrace) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        String cleaned = content.replaceAll("```json", "").replaceAll("```", "").trim();
        try {
            Map<?, ?> map = objectMapper.readValue(cleaned, Map.class);
            return mapToResult(map, rawTrace);
        } catch (Exception e) {
            // 模型可能在 JSON 前后夹带自然语言，尝试截取首尾大括号内的 JSON 部分
            String extracted = extractJsonBlock(cleaned);
            if (extracted != null) {
                try {
                    Map<?, ?> map = objectMapper.readValue(extracted, Map.class);
                    return mapToResult(map, rawTrace);
                } catch (Exception ex) {
                    log.warn("AI响应解析失败(截取后): {}", ex.getMessage());
                }
            } else {
                log.warn("AI响应解析失败: {}", e.getMessage());
            }
            return null;
        }
    }

    // 尝试从混合文本中提取第一对大括号包裹的 JSON 对象
    private String extractJsonBlock(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1).trim();
        }
        return null;
    }

    private InvestigationResult mapToResult(Map<?, ?> map, String rawTrace) {
        String summary = asString(map.get("summary"), "调查完成");
        InvestigationDecision decision = toDecision(asString(map.get("decision"), "UNCERTAIN"));
        List<String> logs = toList(map.get("log_evidence"));
        List<String> dataPoints = toList(map.get("data_points"));
        List<String> code = toList(map.get("code_evidence"));
        List<String> docs = toList(map.get("doc_refs"));
        List<String> techPaths = toList(map.get("tech_paths"));
        String suggestion = asString(map.get("suggestion"), null);
        String trace = asString(map.get("raw_trace"), rawTrace);
        return new InvestigationResult(summary, decision, logs, dataPoints, code, docs, techPaths, suggestion, trace);
    }

    private List<String> toList(Object value) {
        if (value instanceof List<?> list) {
            List<String> result = new ArrayList<>();
            for (Object o : list) {
                if (o != null) {
                    result.add(String.valueOf(o));
                }
            }
            return result;
        }
        if (value == null) {
            return List.of();
        }
        return List.of(String.valueOf(value));
    }

    private InvestigationDecision toDecision(String value) {
        if (!StringUtils.hasText(value)) {
            return InvestigationDecision.UNCERTAIN;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.contains("WILL_FAIL") || normalized.contains("FAIL")) {
            return InvestigationDecision.WILL_FAIL;
        }
        if (normalized.contains("WILL_SUCCEED") || normalized.contains("SUCCESS")) {
            return InvestigationDecision.WILL_SUCCEED;
        }
        return InvestigationDecision.UNCERTAIN;
    }

    private String asString(Object value, String defaultValue) {
        return value == null ? defaultValue : String.valueOf(value);
    }

    private String buildUserPrompt(String requestId, InvestigationRequest request) {
        String schema = schemaCacheLoader.schemaCache();
        String files = fileListTool.list(new FileListRequest(0, 30, false));
        return """
                调查请求ID: %s
                用户问题: %s
                TraceId: %s
                UserId: %s
                提示: %s
                数据库Schema: %s
                代码文件样本:
                %s
                输出JSON，字段: summary, decision, log_evidence, data_points, code_evidence, doc_refs, tech_paths, suggestion, raw_trace。
                请严格按以下顺序使用工具：日志->数据库->代码->文档，基于证据回答，不要臆测。
                """.formatted(requestId, request.question(), request.traceId(), request.userId(), request.hints(), schema, files);
    }

    private List<String> parseFunctions(String functions) {
        if (!StringUtils.hasText(functions)) {
            return List.of();
        }
        return java.util.Arrays.stream(functions.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private InvestigationResult fallback(String reason, String rawTrace) {
        return new InvestigationResult(
                "AI调查暂不可用",
                InvestigationDecision.UNCERTAIN,
                List.of(reason),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                "请稍后重试或检查AI配置",
                rawTrace);
    }
}
