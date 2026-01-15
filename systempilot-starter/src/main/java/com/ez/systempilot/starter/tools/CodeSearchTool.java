package com.ez.systempilot.starter.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

public class CodeSearchTool {

    private static final Logger log = LoggerFactory.getLogger(CodeSearchTool.class);

    private final List<Path> sourceRoots;
    private final int defaultMaxFiles;
    private final int defaultMaxMatches;

    public CodeSearchTool(String sourceRoot, int defaultMaxFiles, int defaultMaxMatches) {
        this.sourceRoots = parseRoots(sourceRoot);
        this.defaultMaxFiles = defaultMaxFiles;
        this.defaultMaxMatches = defaultMaxMatches;
    }

    public String search(CodeSearchRequest request) {
        if (request == null || !StringUtils.hasText(request.getKeyword())) {
            return "Keyword must not be blank";
        }
        String keyword = request.getKeyword().toLowerCase(Locale.ROOT);
        boolean includeTests = request.getIncludeTests() != null && request.getIncludeTests();
        int maxFiles = request.getMaxFiles() == null ? defaultMaxFiles
                : Math.min(request.getMaxFiles(), defaultMaxFiles);
        int maxMatches = request.getMaxMatchesPerFile() == null ? defaultMaxMatches
                : Math.min(request.getMaxMatchesPerFile(), defaultMaxMatches);
        Map<String, List<String>> matches = new LinkedHashMap<>();
        for (Path root : sourceRoots) {
            List<Path> files = listJavaFiles(root, includeTests, maxFiles * 2);
            for (Path file : files) {
                List<String> lines;
                try {
                    lines = Files.readAllLines(file);
                } catch (IOException e) {
                    continue;
                }
                List<String> hits = new ArrayList<>();
                for (int i = 0; i < lines.size() && hits.size() < maxMatches; i++) {
                    String line = lines.get(i);
                    if (line.toLowerCase(Locale.ROOT).contains(keyword)) {
                        hits.add((i + 1) + ": " + line.trim());
                    }
                }
                if (!hits.isEmpty()) {
                    matches.put(relativize(root, file), hits);
                }
                if (matches.size() >= maxFiles) {
                    break;
                }
            }
            if (matches.size() >= maxFiles) {
                break;
            }
        }
        log.info("代码搜索完成: 关键词={}, 命中文件数={}", keyword, matches.size());
        if (matches.isEmpty()) {
            return "No matches found for keyword: " + keyword;
        }
        StringBuilder sb = new StringBuilder();
        matches.forEach((file, lines) -> {
            sb.append(file).append(System.lineSeparator());
            lines.forEach(l -> sb.append("  ").append(l).append(System.lineSeparator()));
        });
        return sb.toString();
    }

    private List<Path> parseRoots(String roots) {
        return java.util.Arrays.stream(roots.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(p -> Paths.get(p).toAbsolutePath().normalize())
                .collect(Collectors.toList());
    }

    private List<Path> listJavaFiles(Path root, boolean includeTests, int limit) {
        try (Stream<Path> stream = Files.walk(root)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> includeTests || !p.toString().contains("/test/"))
                    .limit(limit)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.warn("Failed to walk source root {}", root);
            return java.util.Collections.emptyList();
        }
    }

    private String relativize(Path root, Path file) {
        if (file.startsWith(root)) {
            return root.relativize(file).toString();
        }
        return file.toString();
    }
}
