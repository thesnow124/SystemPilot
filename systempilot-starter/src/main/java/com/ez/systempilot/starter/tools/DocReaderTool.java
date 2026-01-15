package com.ez.systempilot.starter.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.springframework.util.StringUtils;

public class DocReaderTool {

    private final Path docRoot;
    private final Path readmePath;
    private final int defaultMaxLines;
    private final int maxLinesLimit;
    private final int maxBytes;

    public DocReaderTool(String docRoot, String readme, int defaultMaxLines, int maxLinesLimit, int maxBytes) {
        this.docRoot = Paths.get(docRoot).toAbsolutePath().normalize();
        this.readmePath = Paths.get(readme).toAbsolutePath().normalize();
        this.defaultMaxLines = defaultMaxLines;
        this.maxLinesLimit = maxLinesLimit;
        this.maxBytes = maxBytes;
    }

    public String read(DocRequest request) {
        if (request == null || !StringUtils.hasText(request.getPath())) {
            return "Doc path must not be blank";
        }
        Path path = resolvePath(request.getPath());
        if (path == null) {
            return "Doc path is not allowed";
        }
        if (!Files.exists(path)) {
            return "Doc not found: " + path;
        }
        int maxLines = resolveMaxLines(request.getMaxLines());
        try {
            long size = Files.size(path);
            if (size > maxBytes) {
                return "Doc too large to read (" + size + " bytes > " + maxBytes + ")";
            }
            List<String> lines = Files.readAllLines(path);
            return String.join(System.lineSeparator(),
                    lines.stream().limit(maxLines).collect(java.util.stream.Collectors.toList()));
        } catch (IOException e) {
            return "Failed to read doc: " + e.getMessage();
        }
    }

    private Path resolvePath(String raw) {
        Path candidate = Paths.get(raw);
        if (!candidate.isAbsolute()) {
            if ("README.md".equalsIgnoreCase(raw)) {
                candidate = readmePath;
            } else {
                candidate = docRoot.resolve(raw);
            }
        }
        candidate = candidate.toAbsolutePath().normalize();
        if (candidate.startsWith(docRoot) || candidate.equals(readmePath)) {
            return candidate;
        }
        return null;
    }

    private int resolveMaxLines(Integer maxLines) {
        int value = maxLines == null ? defaultMaxLines : maxLines;
        value = Math.max(1, value);
        return Math.min(value, maxLinesLimit);
    }
}
