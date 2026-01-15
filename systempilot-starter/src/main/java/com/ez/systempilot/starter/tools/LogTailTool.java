package com.ez.systempilot.starter.tools;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

public class LogTailTool {

    private static final Logger log = LoggerFactory.getLogger(LogTailTool.class);

    private final Path logPath;
    private final int defaultMaxLines;
    private final int maxLines;
    private final int maxBytes;

    public LogTailTool(String logPath, int defaultMaxLines, int maxLines, int maxBytes) {
        this.logPath = Paths.get(logPath).toAbsolutePath().normalize();
        this.defaultMaxLines = defaultMaxLines;
        this.maxLines = maxLines;
        this.maxBytes = maxBytes;
    }

    public String read(LogQuery query) {
        if (!Files.exists(logPath)) {
            return "Log file not found: " + logPath;
        }
        int limit = resolveMaxLines(query);
        List<String> lines = tail(logPath, limit);
        if (lines.isEmpty()) {
            return "No log content available";
        }
        String traceId = query.getTraceId();
        List<String> keywords = query.getKeywords();
        List<String> filtered = lines.stream()
                .filter(line -> filter(line, traceId, keywords))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) {
            return "No matching log lines for given filters";
        }
        log.info("日志读取完成: 原始行数={}, 过滤后行数={}", lines.size(), filtered.size());
        return String.join(System.lineSeparator(), filtered);
    }

    private boolean filter(String line, String traceId, List<String> keywords) {
        if (StringUtils.hasText(traceId) && !line.contains(traceId)) {
            return false;
        }
        if (keywords == null || keywords.isEmpty()) {
            return true;
        }
        String lower = line.toLowerCase(Locale.ROOT);
        return keywords.stream().filter(Objects::nonNull)
                .anyMatch(k -> lower.contains(k.toLowerCase(Locale.ROOT)));
    }

    private int resolveMaxLines(LogQuery query) {
        int requested = query.getMaxLines() == null ? defaultMaxLines : query.getMaxLines();
        int bounded = Math.max(1, requested);
        return Math.min(bounded, maxLines);
    }

    private List<String> tail(Path path, int maxLines) {
        List<String> result = new ArrayList<>();
        long fileLength;
        try {
            fileLength = Files.size(path);
        } catch (IOException e) {
            return List.of("Failed to read log size: " + e.getMessage());
        }
        long toRead = Math.min(maxBytes, fileLength);
        try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "r")) {
            long start = Math.max(0, fileLength - toRead);
            raf.seek(start);
            byte[] buffer = new byte[(int) toRead];
            raf.readFully(buffer);
            String content = new String(buffer, StandardCharsets.UTF_8);
            String[] split = content.split("\\R");
            for (int i = split.length - 1; i >= 0 && result.size() < maxLines; i--) {
                result.add(split[i]);
            }
        } catch (IOException e) {
            return List.of("Failed to read log file: " + e.getMessage());
        }
        return result;
    }
}
