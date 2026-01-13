package com.ez.systempilot.detective.tools;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class LogReaderTool {

    private static final Logger log = LoggerFactory.getLogger(LogReaderTool.class);

    private final Path logPath;
    private final int defaultMaxLines;
    private final int maxLinesLimit;
    private final int maxBytes;

    public LogReaderTool(
            @Value("${systempilot.detective.logs.path:logs/app.log}") String logPath,
            @Value("${systempilot.detective.logs.default-max-lines:200}") int defaultMaxLines,
            @Value("${systempilot.detective.logs.max-lines:500}") int maxLinesLimit,
            @Value("${systempilot.detective.logs.max-bytes:262144}") int maxBytes) {
        this.logPath = Paths.get(logPath).toAbsolutePath().normalize();
        this.defaultMaxLines = defaultMaxLines;
        this.maxLinesLimit = maxLinesLimit;
        this.maxBytes = maxBytes;
    }

    public String read(LogQuery query) {
        if (!Files.exists(logPath)) {
            return "Log file not found: " + logPath;
        }
        int maxLines = resolveMaxLines(query);
        List<String> lines = tail(logPath, maxLines);
        if (lines.isEmpty()) {
            return "No log content available";
        }
        String traceId = query.traceId();
        List<String> keywords = query.keywords();
        List<String> filtered = lines.stream()
                .filter(line -> filter(line, traceId, keywords))
                .collect(Collectors.toList());
        log.info("读取日志: path={}, totalLines={}, filtered={}", logPath, lines.size(), filtered.size());
        if (filtered.isEmpty()) {
            return "No matching log lines for given filters";
        }
        return filtered.stream().collect(Collectors.joining(System.lineSeparator()));
    }

    private boolean filter(String line, String traceId, List<String> keywords) {
        if (StringUtils.hasText(traceId) && !line.contains(traceId)) {
            return false;
        }
        if (keywords == null || keywords.isEmpty()) {
            return false;
        }
        String lower = line.toLowerCase(Locale.ROOT);
        return keywords.stream().filter(Objects::nonNull).anyMatch(k -> lower.contains(k.toLowerCase(Locale.ROOT)));
    }

    private int resolveMaxLines(LogQuery query) {
        int requested = query.maxLines() == null ? defaultMaxLines : query.maxLines();
        return Math.min(Math.max(1, requested), maxLinesLimit);
    }

    private List<String> tail(Path path, int maxLines) {
        List<String> result = new ArrayList<>();
        long fileLength;
        try {
            fileLength = Files.size(path);
        } catch (IOException e) {
            List<String> errors = new ArrayList<>();
            errors.add("Failed to read log size: " + e.getMessage());
            return errors;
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
            List<String> errors = new ArrayList<>();
            errors.add("Failed to read log file: " + e.getMessage());
            return errors;
        }
        return result;
    }
}
