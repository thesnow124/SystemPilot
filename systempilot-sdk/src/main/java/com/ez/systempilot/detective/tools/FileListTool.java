package com.ez.systempilot.detective.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileListTool {

    private final List<Path> sourceRoots;
    private final int defaultLimit;
    private final int maxLimit;

    public FileListTool(
            @Value("${systempilot.detective.source.root:src/main/java}") String sourceRoot,
            @Value("${systempilot.detective.files.default-limit:50}") int defaultLimit,
            @Value("${systempilot.detective.files.max-limit:200}") int maxLimit) {
        this.sourceRoots = Arrays.stream(sourceRoot.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(p -> Paths.get(p).toAbsolutePath().normalize())
                .collect(Collectors.toList());
        this.defaultLimit = defaultLimit;
        this.maxLimit = maxLimit;
    }

    public String list(FileListRequest request) {
        int offset = request.offset() == null ? 0 : Math.max(0, request.offset());
        int limit = request.limit() == null ? defaultLimit : Math.min(request.limit(), maxLimit);
        boolean includeTests = request.includeTests() != null && request.includeTests();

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
