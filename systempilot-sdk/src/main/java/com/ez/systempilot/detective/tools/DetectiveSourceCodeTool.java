package com.ez.systempilot.detective.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DetectiveSourceCodeTool {

    private static final Logger log = LoggerFactory.getLogger(DetectiveSourceCodeTool.class);

    private final List<Path> sourceRoots;
    private final int defaultContextSize;
    private final int maxContextSize;

    public DetectiveSourceCodeTool(
            @Value("${systempilot.detective.source.root:src/main/java}") String sourceRoot,
            @Value("${systempilot.detective.source.default-context:20}") int defaultContextSize,
            @Value("${systempilot.detective.source.max-context:60}") int maxContextSize) {
        this.sourceRoots = parseRoots(sourceRoot);
        this.defaultContextSize = defaultContextSize;
        this.maxContextSize = maxContextSize;
    }

    public String read(SourceRequest request) {
        if (request == null || !StringUtils.hasText(request.className())) {
            return "Invalid request: className must not be blank";
        }
        if (request.lineNumber() == null || request.lineNumber() <= 0) {
            return "Invalid request: lineNumber must be positive";
        }
        int contextSize = resolveContext(request.contextSize());
        Path filePath = resolveFile(request.className());
        if (filePath == null) {
            return "Source file not found for class " + request.className();
        }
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
        log.info("读取源码片段: class={}, line={}, context={}, outputChars={}", request.className(),
                request.lineNumber(), contextSize, sb.length());
        return sb.toString();
    }

    private int resolveContext(Integer contextSize) {
        int value = contextSize == null ? defaultContextSize : contextSize;
        value = Math.max(1, value);
        return Math.min(value, maxContextSize);
    }

    private List<Path> parseRoots(String roots) {
        return Arrays.stream(roots.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(p -> Paths.get(p).toAbsolutePath().normalize())
                .collect(java.util.stream.Collectors.toList());
    }

    private Path resolveFile(String className) {
        String relative = className.replace('.', '/') + ".java";
        for (Path root : sourceRoots) {
            Path file = root.resolve(relative).toAbsolutePath().normalize();
            if (file.startsWith(root) && Files.exists(file)) {
                return file;
            }
        }
        return null;
    }
}
