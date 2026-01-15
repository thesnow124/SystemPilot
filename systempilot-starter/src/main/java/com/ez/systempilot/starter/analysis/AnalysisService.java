package com.ez.systempilot.starter.analysis;

import com.ez.systempilot.starter.config.AnalysisProperties;
import com.ez.systempilot.starter.config.SystemPilotStarterProperties;
import com.ez.systempilot.starter.tools.CodeSearchRequest;
import com.ez.systempilot.starter.tools.CodeSearchTool;
import com.ez.systempilot.starter.tools.DocReaderTool;
import com.ez.systempilot.starter.tools.DocRequest;
import com.ez.systempilot.starter.tools.FileIndexTool;
import com.ez.systempilot.starter.tools.FileListRequest;
import com.ez.systempilot.starter.tools.LogQuery;
import com.ez.systempilot.starter.tools.LogTailTool;
import com.ez.systempilot.starter.tools.ReadonlySqlTool;
import com.ez.systempilot.starter.tools.SchemaSnapshotLoader;
import com.ez.systempilot.starter.tools.SourceSnippetRequest;
import com.ez.systempilot.starter.tools.SourceSnippetTool;
import com.ez.systempilot.starter.tools.SqlQuery;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.ToolExecution;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

    private final AnalysisAssistant assistant;
    private final SystemPilotStarterProperties starterProperties;
    private final AnalysisProperties analysisProperties;
    private final List<String> functionList;
    private final LogTailTool logTailTool;
    private final ReadonlySqlTool readonlySqlTool;
    private final SourceSnippetTool sourceSnippetTool;
    private final CodeSearchTool codeSearchTool;
    private final FileIndexTool fileIndexTool;
    private final DocReaderTool docReaderTool;
    private final SchemaSnapshotLoader schemaSnapshotLoader;

    public AnalysisService(ChatLanguageModel chatLanguageModel,
            SystemPilotStarterProperties starterProperties,
            AnalysisProperties analysisProperties,
            LogTailTool logTailTool,
            @Nullable ReadonlySqlTool readonlySqlTool,
            SourceSnippetTool sourceSnippetTool,
            CodeSearchTool codeSearchTool,
            FileIndexTool fileIndexTool,
            DocReaderTool docReaderTool,
            @Nullable SchemaSnapshotLoader schemaSnapshotLoader) {
        this.starterProperties = starterProperties;
        this.analysisProperties = analysisProperties;
        this.logTailTool = logTailTool;
        this.readonlySqlTool = readonlySqlTool;
        this.sourceSnippetTool = sourceSnippetTool;
        this.codeSearchTool = codeSearchTool;
        this.fileIndexTool = fileIndexTool;
        this.docReaderTool = docReaderTool;
        this.schemaSnapshotLoader = schemaSnapshotLoader;
        this.functionList = parseFunctions(analysisProperties.getFunctions());
        this.assistant = AiServices.builder(AnalysisAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .systemMessageProvider(__ -> analysisProperties.getSystemPrompt())
                .tools(buildToolObjects(functionList))
                .build();
    }

    public AnalysisResult analyze(String requestId, AnalysisRequest request) {
        boolean fallback = starterProperties.isForceFallback()
                || !StringUtils.hasText(starterProperties.getAi().getApiKey());
        if (fallback) {
            return AnalysisResult.fallback("AI已禁用或缺少apiKey");
        }
        if (functionList.isEmpty()) {
            return AnalysisResult.fallback("未配置可用工具");
        }
        String userPrompt = buildPrompt(requestId, request);
        log.info("故障分析开始: requestId={}, 函数列表={}, prompt预览={}", requestId, functionList, truncate(userPrompt, 400));
        Result<AnalysisAnswer> result;
        try {
            result = assistant.analyze(userPrompt);
        } catch (Exception e) {
            log.warn("分析调用失败: {}", e.getMessage(), e);
            return AnalysisResult.fallback("AI调用失败");
        }
        AnalysisAnswer answer = result == null ? null : result.content();
        if (answer == null) {
            log.warn("分析响应为空");
            return AnalysisResult.fallback("AI响应为空");
        }
        log.info("分析响应预览: summary={}, tech={}, decision={}", truncate(answer.getSummary(), 120),
                truncate(answer.getTechRootCause(), 160), truncate(answer.getDecision(), 40));
        logToolExecutions(result.toolExecutions());
        return mapToResult(answer, request == null ? null : request.getFilteredStack(),
                request == null ? null : request.getTraceId());
    }

    private List<Object> buildToolObjects(List<String> enabled) {
        if (enabled == null || enabled.isEmpty()) {
            return Collections.emptyList();
        }
        List<Object> tools = new ArrayList<>();
        for (String name : enabled) {
            switch (name) {
                case "readLogs":
                    tools.add(new ReadLogsTool(logTailTool));
                    break;
                case "runReadonlySql":
                    tools.add(new RunReadonlySqlTool(readonlySqlTool));
                    break;
                case "readSourceSnippet":
                    tools.add(new ReadSourceSnippetTool(sourceSnippetTool));
                    break;
                case "searchCode":
                    tools.add(new SearchCodeTool(codeSearchTool));
                    break;
                case "listFiles":
                    tools.add(new ListFilesTool(fileIndexTool));
                    break;
                case "readDoc":
                    tools.add(new ReadDocTool(docReaderTool));
                    break;
                default:
                    break;
            }
        }
        return tools;
    }

    private void logToolExecutions(List<ToolExecution> executions) {
        if (executions == null || executions.isEmpty()) {
            log.info("未检测到工具调用或工具返回为空");
            return;
        }
        for (ToolExecution exec : executions) {
            String name = exec.request() == null ? "unknown" : exec.request().name();
            log.info("工具已执行: {} args={} result预览={}", name,
                    exec.request() == null ? "null" : truncate(String.valueOf(exec.request().arguments()), 160),
                    truncate(exec.result(), 160));
        }
    }

    private AnalysisResult mapToResult(AnalysisAnswer answer, String rawStack, String rawTrace) {
        String summary = asString(answer.getSummary(), "分析完成");
        String tech = asString(answer.getTechRootCause(), null);
        String data = asString(answer.getDataEvidence(), null);
        String userFriendly = asString(answer.getUserFriendly(), null);
        String suggestion = asString(answer.getSuggestion(), null);
        String codeExcerpt = asString(answer.getCodeExcerpt(), null);
        String stack = asString(answer.getRawStack(), rawStack);
        AnalysisDecision decision = toDecision(asString(answer.getDecision(), null));
        List<String> logs = toList(answer.getLogEvidence());
        List<String> points = toList(answer.getDataPoints());
        List<String> code = toList(answer.getCodeEvidence());
        List<String> docs = toList(answer.getDocRefs());
        List<String> paths = toList(answer.getTechPaths());
        String trace = asString(answer.getRawTrace(), rawTrace);
        return new AnalysisResult(summary, tech, data, userFriendly, suggestion, stack, codeExcerpt, decision, logs,
                points, code, docs, paths, trace);
    }

    private String buildPrompt(String requestId, AnalysisRequest request) {
        String schema = analysisProperties.isSchemaEnabled() && schemaSnapshotLoader != null
                ? schemaSnapshotLoader.getSchemaCache()
                : "Schema disabled";
        String fileSamples = fileIndexTool.list(new FileListRequest(0, 30, false));
        StringBuilder sb = new StringBuilder();
        sb.append("分析请求ID: ").append(requestId).append(System.lineSeparator());
        if (request != null && StringUtils.hasText(request.getExceptionType())) {
            sb.append("异常类型: ").append(request.getExceptionType()).append(System.lineSeparator());
            sb.append("异常信息: ").append(request.getExceptionMessage()).append(System.lineSeparator());
            sb.append("过滤堆栈:").append(System.lineSeparator()).append(request.getFilteredStack())
                    .append(System.lineSeparator());
        }
        if (request != null && StringUtils.hasText(request.getQuestion())) {
            sb.append("用户问题: ").append(request.getQuestion()).append(System.lineSeparator());
        }
        sb.append("TraceId: ").append(request == null ? "" : asString(request.getTraceId(), "")).append(System.lineSeparator());
        sb.append("UserId: ").append(request == null ? "" : asString(request.getUserId(), "")).append(System.lineSeparator());
        sb.append("提示: ").append(request == null ? "" : asString(request.getHints(), "")).append(System.lineSeparator());
        sb.append("数据库Schema: ").append(schema).append(System.lineSeparator());
        sb.append("代码文件样本:").append(System.lineSeparator()).append(fileSamples).append(System.lineSeparator());
        sb.append("请使用工具收集证据后输出 JSON，字段: summary, tech_root_cause, data_evidence, user_friendly, suggestion, raw_stack, code_excerpt, decision, log_evidence, data_points, code_evidence, doc_refs, tech_paths, raw_trace。若有异常堆栈优先源码/SQL，无异常时先日志。");
        return sb.toString();
    }

    private List<String> parseFunctions(String functions) {
        if (!StringUtils.hasText(functions)) {
            return Collections.emptyList();
        }
        return Arrays.stream(functions.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());
    }

    private AnalysisDecision toDecision(String value) {
        if (!StringUtils.hasText(value)) {
            return AnalysisDecision.UNCERTAIN;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.contains("WILL_FAIL") || normalized.contains("FAIL")) {
            return AnalysisDecision.WILL_FAIL;
        }
        if (normalized.contains("WILL_SUCCEED") || normalized.contains("SUCCESS")) {
            return AnalysisDecision.WILL_SUCCEED;
        }
        return AnalysisDecision.UNCERTAIN;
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

    private String asString(Object value, String defaultValue) {
        return value == null ? defaultValue : String.valueOf(value);
    }

    private String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "...";
    }

    private static class ReadLogsTool {

        private final LogTailTool delegate;

        ReadLogsTool(LogTailTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "readLogs", value = "倒序读取应用日志，可过滤 traceId/关键词")
        public String readLogs(String traceId, List<String> keywords, Integer maxLines) {
            if (delegate == null) {
                return "日志工具不可用：缺少 LogTailTool 配置";
            }
            return delegate.read(new LogQuery(traceId, keywords, maxLines));
        }
    }

    private static class RunReadonlySqlTool {

        private static final ObjectMapper JSON = new ObjectMapper();

        private final ReadonlySqlTool delegate;

        RunReadonlySqlTool(ReadonlySqlTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "runReadonlySql", value = "执行只读 SQL，自动追加 LIMIT")
        public String runReadonlySql(String sql) throws Exception {
            if (delegate == null) {
                return "只读 SQL 工具不可用：缺少 DataSource/JdbcTemplate";
            }
            return JSON.writeValueAsString(delegate.query(new SqlQuery(sql)));
        }
    }

    private static class ReadSourceSnippetTool {

        private final SourceSnippetTool delegate;

        ReadSourceSnippetTool(SourceSnippetTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "readSourceSnippet", value = "读取指定 Java 类的源码片段")
        public String readSourceSnippet(String className, Integer lineNumber, Integer contextSize) {
            return delegate.read(new SourceSnippetRequest(className, lineNumber, contextSize));
        }
    }

    private static class SearchCodeTool {

        private final CodeSearchTool delegate;

        SearchCodeTool(CodeSearchTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "searchCode", value = "关键字搜索代码")
        public String searchCode(String keyword, Integer maxFiles, Integer maxMatchesPerFile, Boolean includeTests) {
            if (delegate == null) {
                return "代码搜索不可用：缺少 CodeSearchTool 配置";
            }
            return delegate.search(new CodeSearchRequest(keyword, maxFiles, maxMatchesPerFile, includeTests));
        }
    }

    private static class ListFilesTool {

        private final FileIndexTool delegate;

        ListFilesTool(FileIndexTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "listFiles", value = "列出 Java 文件")
        public String listFiles(Integer offset, Integer limit, Boolean includeTests) {
            if (delegate == null) {
                return "文件枚举不可用：缺少 FileIndexTool 配置";
            }
            return delegate.list(new FileListRequest(offset, limit, includeTests != null && includeTests));
        }
    }

    private static class ReadDocTool {

        private final DocReaderTool delegate;

        ReadDocTool(DocReaderTool delegate) {
            this.delegate = delegate;
        }

        @Tool(name = "readDoc", value = "读取项目文档或 README")
        public String readDoc(String path, Integer maxLines) {
            if (delegate == null) {
                return "文档读取不可用：缺少 DocReaderTool 配置";
            }
            return delegate.read(new DocRequest(path, maxLines));
        }
    }
}
