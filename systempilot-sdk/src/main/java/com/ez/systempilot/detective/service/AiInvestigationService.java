package com.ez.systempilot.detective.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.ez.systempilot.detective.config.SchemaCacheLoader;
import com.ez.systempilot.detective.model.InvestigationDecision;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.tools.CodeSearchRequest;
import com.ez.systempilot.detective.tools.CodeSearchTool;
import com.ez.systempilot.detective.tools.DocReaderTool;
import com.ez.systempilot.detective.tools.DocRequest;
import com.ez.systempilot.detective.tools.FileListRequest;
import com.ez.systempilot.detective.tools.FileListTool;
import com.ez.systempilot.detective.tools.LogQuery;
import com.ez.systempilot.detective.tools.LogReaderTool;
import com.ez.systempilot.detective.tools.ReadOnlySqlTool;
import com.ez.systempilot.detective.tools.SourceRequest;
import com.ez.systempilot.detective.tools.SqlQuery;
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
public class AiInvestigationService {

    private static final Logger log = LoggerFactory.getLogger(AiInvestigationService.class);

    private final ChatLanguageModel chatModel;
    private final ObjectMapper objectMapper;
    private final SchemaCacheLoader schemaCacheLoader;
    private final FileListTool fileListTool;
    private final LogReaderTool logReaderTool;
    private final ReadOnlySqlTool readOnlySqlTool;
    private final com.ez.systempilot.detective.tools.DetectiveSourceCodeTool detectiveSourceCodeTool;
    private final CodeSearchTool codeSearchTool;
    private final DocReaderTool docReaderTool;
    private final String systemPrompt;
    private final List<String> functionList;
    private final boolean forceFallback;
    private final String apiKey;
    private final List<ToolSpecification> toolSpecifications;
    private final Map<String, ToolHandler> toolHandlers;

    public AiInvestigationService(ChatLanguageModel chatModel,
            ObjectMapper objectMapper,
            SchemaCacheLoader schemaCacheLoader,
            FileListTool fileListTool,
            LogReaderTool logReaderTool,
            ReadOnlySqlTool readOnlySqlTool,
            com.ez.systempilot.detective.tools.DetectiveSourceCodeTool detectiveSourceCodeTool,
            CodeSearchTool codeSearchTool,
            DocReaderTool docReaderTool,
            @Value("${systempilot.ai.force-fallback:false}") boolean forceFallback,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            @Value("${systempilot.detective.ai.system-prompt:You are a Senior Backend Detective Agent. Use tools to gather evidence.}") String systemPrompt,
            @Value("${systempilot.detective.ai.functions:readAppLogs,executeSqlQuery,readJavaCode,searchCodeBase,listProjectFiles,readProjectDocs}") String functions) {
        this.chatModel = chatModel;
        this.objectMapper = objectMapper;
        this.schemaCacheLoader = schemaCacheLoader;
        this.fileListTool = fileListTool;
        this.logReaderTool = logReaderTool;
        this.readOnlySqlTool = readOnlySqlTool;
        this.detectiveSourceCodeTool = detectiveSourceCodeTool;
        this.codeSearchTool = codeSearchTool;
        this.docReaderTool = docReaderTool;
        this.systemPrompt = systemPrompt;
        this.functionList = parseFunctions(functions);
        this.forceFallback = forceFallback;
        this.apiKey = apiKey;
        this.toolSpecifications = buildToolSpecifications(this.functionList);
        this.toolHandlers = buildToolHandlers();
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
            String content = invokeWithTools(userPrompt);
            log.info("AI调查响应长度={}", content == null ? 0 : content.length());
            InvestigationResult parsed = tryParse(content, request.traceId());
            return parsed != null ? parsed : fallback("AI response empty", request.traceId());
        } catch (Exception ex) {
            log.warn("AI调查调用失败: {}", ex.getMessage());
            return fallback("AI call failed: " + ex.getMessage(), request.traceId());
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
        List<ChatMessage> results = new ArrayList<>();
        for (ToolExecutionRequest request : requests) {
            String output = executeSingleTool(request);
            results.add(ToolExecutionResultMessage.from(request, output));
        }
        return results;
    }

    private String executeSingleTool(ToolExecutionRequest request) {
        ToolHandler handler = toolHandlers.get(request.name());
        if (handler == null) {
            return "Unsupported tool: " + request.name();
        }
        try {
            return handler.apply(request.arguments());
        } catch (Exception e) {
            return "Tool execution failed: " + e.getMessage();
        }
    }

    private Map<String, ToolHandler> buildToolHandlers() {
        Map<String, ToolHandler> handlers = new HashMap<>();
        handlers.put("readAppLogs", args -> {
            LogQuery query = objectMapper.readValue(args, LogQuery.class);
            return logReaderTool.read(query);
        });
        handlers.put("executeSqlQuery", args -> {
            SqlQuery sqlQuery = objectMapper.readValue(args, SqlQuery.class);
            return objectMapper.writeValueAsString(readOnlySqlTool.query(sqlQuery));
        });
        handlers.put("readJavaCode", args -> {
            SourceRequest sourceRequest = objectMapper.readValue(args, SourceRequest.class);
            return detectiveSourceCodeTool.read(sourceRequest);
        });
        handlers.put("searchCodeBase", args -> {
            CodeSearchRequest codeSearchRequest = objectMapper.readValue(args, CodeSearchRequest.class);
            return codeSearchTool.search(codeSearchRequest);
        });
        handlers.put("listProjectFiles", args -> {
            FileListRequest fileListRequest = objectMapper.readValue(args, FileListRequest.class);
            return fileListTool.list(fileListRequest);
        });
        handlers.put("readProjectDocs", args -> {
            DocRequest docRequest = objectMapper.readValue(args, DocRequest.class);
            return docReaderTool.read(docRequest);
        });
        return handlers;
    }

    private List<ToolSpecification> buildToolSpecifications(List<String> enabledFunctions) {
        Map<String, ToolSpecification> allSpecs = new HashMap<>();
        allSpecs.put("readAppLogs", ToolSpecification.builder()
                .name("readAppLogs")
                .description("倒序读取应用日志，支持关键词/traceId过滤")
                .addOptionalParameter("traceId", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("可选，按 traceId 过滤"))
                .addOptionalParameter("keywords", JsonSchemaProperty.type("array"),
                        JsonSchemaProperty.description("关键词列表，任一匹配即可"))
                .addOptionalParameter("maxLines", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("最大返回行数"))
                .build());
        allSpecs.put("executeSqlQuery", ToolSpecification.builder()
                .name("executeSqlQuery")
                .description("执行只读SQL查询，自动追加LIMIT")
                .addParameter("sql", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("必须以 SELECT 开头的只读 SQL"))
                .build());
        allSpecs.put("readJavaCode", ToolSpecification.builder()
                .name("readJavaCode")
                .description("读取指定Java类的源码上下文")
                .addParameter("className", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("Java类全名，如 com.example.Demo"))
                .addOptionalParameter("lineNumber", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("目标行号，从1开始"))
                .addOptionalParameter("contextSize", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("上下文行数，可选"))
                .build());
        allSpecs.put("searchCodeBase", ToolSpecification.builder()
                .name("searchCodeBase")
                .description("关键字搜索代码")
                .addParameter("keyword", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("搜索关键词，大小写不敏感"))
                .addOptionalParameter("maxFiles", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("最大文件数"))
                .addOptionalParameter("maxMatchesPerFile", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("每个文件最大命中行数"))
                .addOptionalParameter("includeTests", JsonSchemaProperty.type("boolean"),
                        JsonSchemaProperty.description("是否包含测试目录"))
                .build());
        allSpecs.put("listProjectFiles", ToolSpecification.builder()
                .name("listProjectFiles")
                .description("列出项目Java文件")
                .addOptionalParameter("offset", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("起始偏移，从0开始"))
                .addOptionalParameter("limit", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("最大数量"))
                .addOptionalParameter("includeTests", JsonSchemaProperty.type("boolean"),
                        JsonSchemaProperty.description("是否包含测试目录"))
                .build());
        allSpecs.put("readProjectDocs", ToolSpecification.builder()
                .name("readProjectDocs")
                .description("读取项目文档")
                .addParameter("path", JsonSchemaProperty.type("string"),
                        JsonSchemaProperty.description("相对 doc/ 或 README 路径，例如 rules.md 或 detective/规划.md"))
                .addOptionalParameter("maxLines", JsonSchemaProperty.type("integer"),
                        JsonSchemaProperty.description("最大返回行数"))
                .build());

        if (enabledFunctions == null || enabledFunctions.isEmpty()) {
            return Collections.emptyList();
        }
        List<ToolSpecification> specs = new ArrayList<>();
        for (String name : enabledFunctions) {
            ToolSpecification spec = allSpecs.get(name);
            if (spec != null) {
                specs.add(spec);
            }
        }
        return specs;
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
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            List<String> result = new ArrayList<>();
            for (Object o : list) {
                if (o != null) {
                    result.add(String.valueOf(o));
                }
            }
            return result;
        }
        if (value == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(String.valueOf(value));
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
        String template = "调查请求ID: %s%n"
                + "用户问题: %s%n"
                + "TraceId: %s%n"
                + "UserId: %s%n"
                + "提示: %s%n"
                + "数据库Schema: %s%n"
                + "代码文件样本:%n"
                + "%s%n"
                + "输出JSON，字段: summary, decision, log_evidence, data_points, code_evidence, doc_refs, tech_paths, suggestion, raw_trace。%n"
                + "请严格按以下顺序使用工具：日志->数据库->代码->文档，基于证据回答，不要臆测。";
        return String.format(template, requestId, request.question(), request.traceId(), request.userId(),
                request.hints(), schema, files);
    }

    private List<String> parseFunctions(String functions) {
        if (!StringUtils.hasText(functions)) {
            return Collections.emptyList();
        }
        return java.util.Arrays.stream(functions.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(java.util.stream.Collectors.toList());
    }

    private InvestigationResult fallback(String reason, String rawTrace) {
        return new InvestigationResult(
                "AI调查暂不可用",
                InvestigationDecision.UNCERTAIN,
                Collections.singletonList(reason),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                "请稍后重试或检查AI配置",
                rawTrace);
    }

    @FunctionalInterface
    private interface ToolHandler {
        String apply(String arguments) throws Exception;
    }
}
