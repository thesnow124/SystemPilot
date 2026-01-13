package com.ez.systempilot.detective.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DocReaderTool {

    private final Path docRoot;
    private final Path readmePath;
    private final int defaultMaxLines;
    private final int maxLinesLimit;
    private final int maxBytes;

    public DocReaderTool(
            @Value("${systempilot.detective.docs.root:doc}") String docRoot,
            @Value("${systempilot.detective.docs.readme:README.md}") String readmePath,
            @Value("${systempilot.detective.docs.default-max-lines:200}") int defaultMaxLines,
            @Value("${systempilot.detective.docs.max-lines:400}") int maxLinesLimit,
            @Value("${systempilot.detective.docs.max-bytes:131072}") int maxBytes) {
        this.docRoot = Paths.get(docRoot).toAbsolutePath().normalize();
        this.readmePath = Paths.get(readmePath).toAbsolutePath().normalize();
        this.defaultMaxLines = defaultMaxLines;
        this.maxLinesLimit = maxLinesLimit;
        this.maxBytes = maxBytes;
    }

    public String read(DocRequest request) {
        if (request == null || !StringUtils.hasText(request.path())) {
            return "Doc path must not be blank";
        }
        Path path = resolvePath(request.path());
        if (path == null) {
            return "Doc path is not allowed";
        }
        if (!Files.exists(path)) {
            return "Doc not found: " + path;
        }
        int maxLines = resolveMaxLines(request.maxLines());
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
                return readmePath;
            }
            candidate = docRoot.resolve(raw);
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
