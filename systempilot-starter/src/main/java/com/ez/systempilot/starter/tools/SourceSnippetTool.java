package com.ez.systempilot.starter.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

public class SourceSnippetTool {

    private static final Logger log = LoggerFactory.getLogger(SourceSnippetTool.class);

    private final List<Path> sourceRoots;
    private final int defaultContext;
    private final int maxContext;

    public SourceSnippetTool(String sourceRoot, int defaultContext, int maxContext) {
        this.sourceRoots = parseRoots(sourceRoot);
        this.defaultContext = defaultContext;
        this.maxContext = maxContext;
    }

    public String read(SourceSnippetRequest request) {
        if (request == null || !StringUtils.hasText(request.getClassName())) {
            return "Invalid request: className must not be blank";
        }
        if (request.getLineNumber() == null || request.getLineNumber() <= 0) {
            return "Invalid request: lineNumber must be positive";
        }
        int context = resolveContext(request.getContextSize());
        List<String> attempts = new ArrayList<>();
        for (Path root : sourceRoots) {
            Path filePath = root.resolve(request.getClassName().replace('.', '/') + ".java")
                    .toAbsolutePath().normalize();
            if (!filePath.startsWith(root)) {
                attempts.add("Invalid resolved path under root " + root);
                continue;
            }
            if (!Files.exists(filePath)) {
                attempts.add("Not found under " + root);
                continue;
            }
            List<String> lines;
            try {
                lines = Files.readAllLines(filePath);
            } catch (IOException e) {
                attempts.add("Read failed at " + filePath + ": " + e.getMessage());
                continue;
            }
            int total = lines.size();
            if (request.getLineNumber() > total) {
                return "Line number " + request.getLineNumber() + " out of range, file has " + total + " lines";
            }
            int start = Math.max(1, request.getLineNumber() - context);
            int end = Math.min(total, request.getLineNumber() + context);
            StringBuilder sb = new StringBuilder();
            sb.append("File: ").append(filePath).append(System.lineSeparator());
            for (int i = start; i <= end; i++) {
                String prefix = i == request.getLineNumber() ? ">>" : "  ";
                sb.append(prefix).append(String.format("%4d", i)).append(": ").append(lines.get(i - 1))
                        .append(System.lineSeparator());
            }
            log.info("生成源码片段: class={}, line={}, context={}, 字符数={}, root={}",
                    request.getClassName(), request.getLineNumber(), context, sb.length(), root);
            return sb.toString();
        }
        return "未找到源码文件: " + request.getClassName() + "，尝试路径=" + String.join(" | ", attempts);
    }

    private int resolveContext(Integer value) {
        int c = value == null ? defaultContext : value;
        c = Math.max(1, c);
        return Math.min(c, maxContext);
    }

    private List<Path> parseRoots(String raw) {
        if (!StringUtils.hasText(raw)) {
            return List.of(Paths.get("src/main/java").toAbsolutePath().normalize());
        }
        List<Path> roots = new ArrayList<>();
        Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .forEach(r -> roots.add(Paths.get(r).toAbsolutePath().normalize()));
        if (roots.isEmpty()) {
            roots.add(Paths.get("src/main/java").toAbsolutePath().normalize());
        }
        return roots;
    }
}
