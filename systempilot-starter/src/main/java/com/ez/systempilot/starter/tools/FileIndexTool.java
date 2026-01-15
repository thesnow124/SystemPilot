package com.ez.systempilot.starter.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.util.StringUtils;

public class FileIndexTool {

    private final List<Path> sourceRoots;
    private final int defaultLimit;
    private final int maxLimit;

    public FileIndexTool(String sourceRoot, int defaultLimit, int maxLimit) {
        this.sourceRoots = Arrays.stream(sourceRoot.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(p -> Paths.get(p).toAbsolutePath().normalize())
                .collect(Collectors.toList());
        this.defaultLimit = defaultLimit;
        this.maxLimit = maxLimit;
    }

    public String list(FileListRequest request) {
        int offset = request.getOffset() == null ? 0 : Math.max(0, request.getOffset());
        int limit = request.getLimit() == null ? defaultLimit : Math.min(request.getLimit(), maxLimit);
        boolean includeTests = request.getIncludeTests() != null && request.getIncludeTests();
        List<String> files = scan(includeTests, offset, limit);
        if (files.isEmpty()) {
            return "No Java files found.";
        }
        return String.join(System.lineSeparator(), files);
    }

    private List<String> scan(boolean includeTests, int offset, int limit) {
        List<String> result = new java.util.ArrayList<>();
        for (Path root : sourceRoots) {
            try (Stream<Path> stream = Files.walk(root)) {
                List<String> collected = stream.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".java"))
                        .filter(p -> includeTests || !p.toString().contains("/test/"))
                        .sorted(Comparator.comparing(Path::toString))
                        .skip(offset)
                        .limit(limit - result.size())
                        .map(p -> root.relativize(p).toString())
                        .collect(Collectors.toList());
                result.addAll(collected);
                if (result.size() >= limit) {
                    break;
                }
            } catch (IOException e) {
                result.add("Failed to list files under " + root + ": " + e.getMessage());
            }
        }
        return result;
    }
}
