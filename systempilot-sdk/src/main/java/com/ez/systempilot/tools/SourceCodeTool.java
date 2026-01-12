package com.ez.systempilot.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SourceCodeTool {

    // 读取指定类的源码片段，提供给 AI 诊断
    private static final Logger log = LoggerFactory.getLogger(SourceCodeTool.class);

    private final Path sourceRoot;
    private final int defaultContextSize;

    public SourceCodeTool(@Value("${systempilot.source.root:src/main/java}") String sourceRoot,
            @Value("${systempilot.source.context-size:20}") int defaultContextSize) {
        this.sourceRoot = Paths.get(sourceRoot).toAbsolutePath().normalize();
        this.defaultContextSize = defaultContextSize;
    }

    public String readSourceCode(SourceRequest request) {
        if (request == null || !StringUtils.hasText(request.className())) {
            return "Invalid request: className must not be blank";
        }
        if (request.lineNumber() <= 0) {
            return "Invalid request: lineNumber must be positive";
        }
        int contextSize = request.contextSize() != null && request.contextSize() > 0 ? request.contextSize()
                : defaultContextSize;
        Path filePath = sourceRoot.resolve(request.className().replace('.', '/') + ".java").toAbsolutePath().normalize();
        if (!filePath.startsWith(sourceRoot)) {
            return "Invalid path resolved for class: " + request.className();
        }
        if (!Files.exists(filePath)) {
            return "Source file not found for class " + request.className() + " at " + filePath;
        }
        log.info("读取源码片段: class={}, line={}, contextSize={}, path={}", request.className(),
                request.lineNumber(), contextSize, filePath);
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (IOException e) {
            return "Failed to read source file: " + e.getMessage();
        }
        int total = lines.size();
        if (request.lineNumber() > total) {
            return "Line number " + request.lineNumber() + " out of range, file has " + total + " lines";
        }
        int start = Math.max(1, request.lineNumber() - contextSize);
        int end = Math.min(total, request.lineNumber() + contextSize);
        StringBuilder sb = new StringBuilder();
        sb.append("File: ").append(filePath).append(System.lineSeparator());
        for (int i = start; i <= end; i++) {
            String prefix = i == request.lineNumber() ? ">>" : "  ";
            sb.append(prefix).append(String.format("%4d", i)).append(": ").append(lines.get(i - 1))
                    .append(System.lineSeparator());
        }
        log.info("源码片段生成完成: path={}, lines={}..{}, totalLines={}, outputChars={}", filePath, start, end,
                total, sb.length());
        return sb.toString();
    }
}
