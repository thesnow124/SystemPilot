package com.ez.systempilot.detective.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CodeSearchTool {

    private static final Logger log = LoggerFactory.getLogger(CodeSearchTool.class);

    private final List<Path> sourceRoots;
    private final int maxFiles;
    private final int maxMatchesPerFile;

    public CodeSearchTool(
            @Value("${systempilot.detective.source.root:src/main/java}") String sourceRoot,
            @Value("${systempilot.detective.search.max-files:20}") int maxFiles,
            @Value("${systempilot.detective.search.max-matches-per-file:5}") int maxMatchesPerFile) {
        this.sourceRoots = Arrays.stream(sourceRoot.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(p -> Paths.get(p).toAbsolutePath().normalize())
                .collect(Collectors.toList());
        this.maxFiles = maxFiles;
        this.maxMatchesPerFile = maxMatchesPerFile;
    }

    public String search(CodeSearchRequest request) {
        if (request == null || !StringUtils.hasText(request.keyword())) {
            return "Keyword must not be blank";
        }
        String keyword = request.keyword().toLowerCase(Locale.ROOT);
        boolean includeTests = request.includeTests() != null && request.includeTests();
        int fileLimit = request.maxFiles() == null ? maxFiles : Math.min(request.maxFiles(), maxFiles);
        int matchLimit = request.maxMatchesPerFile() == null ? maxMatchesPerFile
                : Math.min(request.maxMatchesPerFile(), maxMatchesPerFile);
        List<Path> files = listJavaFiles(includeTests, fileLimit);
        Map<String, List<String>> matches = new LinkedHashMap<>();
        for (Path file : files) {
            List<String> lines;
            try {
                lines = Files.readAllLines(file);
            } catch (IOException e) {
                continue;
            }
            List<String> hit = new ArrayList<>();
            for (int i = 0; i < lines.size() && hit.size() < matchLimit; i++) {
                String line = lines.get(i);
                if (line.toLowerCase(Locale.ROOT).contains(keyword)) {
                    hit.add((i + 1) + ": " + line.trim());
                }
            }
            if (!hit.isEmpty()) {
                matches.put(relativize(file), hit);
            }
            if (matches.size() >= fileLimit) {
                break;
            }
        }
        log.info("代码搜索完成: keyword={}, filesSearched={}, matches={}", keyword, files.size(), matches.size());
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

    private List<Path> listJavaFiles(boolean includeTests, int fileLimit) {
        List<Path> results = new ArrayList<>();
        for (Path root : sourceRoots) {
            try (Stream<Path> stream = Files.walk(root)) {
                List<Path> collected = stream.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".java"))
                        .filter(p -> includeTests || !p.toString().contains("/test/"))
                        .limit(fileLimit * 2L)
                        .collect(Collectors.toList());
                results.addAll(collected);
            } catch (IOException e) {
                log.warn("扫描源码目录失败: {}", root);
            }
            if (results.size() >= fileLimit) {
                break;
            }
        }
        return results;
    }

    private String relativize(Path file) {
        for (Path root : sourceRoots) {
            if (file.startsWith(root)) {
                return root.relativize(file).toString();
            }
        }
        return file.toString();
    }
}
