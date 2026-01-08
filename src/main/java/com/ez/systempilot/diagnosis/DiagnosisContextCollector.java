package com.ez.systempilot.diagnosis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DiagnosisContextCollector {

    private static final Pattern PHONE_PATTERN = Pattern.compile("\\b1\\d{10}\\b");
    private static final Pattern ID_PATTERN = Pattern.compile("\\b\\d{17}[\\dXx]\\b");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private final List<String> allowedPackages;
    private final int maxDepth;
    private final boolean desensitize;

    public DiagnosisContextCollector(@Value("${systempilot.stack.allowed-packages:com.ez}") String allowedPackages,
            @Value("${systempilot.stack.max-depth:30}") int maxDepth,
            @Value("${systempilot.stack.desensitize:true}") boolean desensitize) {
        this.allowedPackages = parseAllowedPackages(allowedPackages);
        this.maxDepth = Math.max(1, maxDepth);
        this.desensitize = desensitize;
    }

    public DiagnosisContext collect(Throwable throwable) {
        if (throwable == null) {
            return new DiagnosisContext("none", "no exception", "", null, null);
        }
        String message = sanitize(throwable.getMessage());
        StackSelection selection = filterStack(throwable.getStackTrace());
        String rendered = render(selection.renderedLines());
        return new DiagnosisContext(throwable.getClass().getName(), message, rendered, selection.topClassName(),
                selection.topLineNumber());
    }

    private StackSelection filterStack(StackTraceElement[] elements) {
        List<StackTraceElement> list = Arrays.asList(elements);
        List<StackTraceElement> filtered = list.stream()
                .filter(e -> allowedPackages.isEmpty()
                        || allowedPackages.stream().anyMatch(p -> e.getClassName().startsWith(p)))
                .limit(maxDepth)
                .toList();

        List<StackTraceElement> chosen = filtered.isEmpty()
                ? list.stream().limit(maxDepth).toList()
                : filtered;

        List<String> rendered = new ArrayList<>();
        for (int i = 0; i < chosen.size(); i++) {
            StackTraceElement e = chosen.get(i);
            rendered.add("#" + (i + 1) + " " + sanitize(e.toString()));
        }
        StackTraceElement top = chosen.isEmpty() ? null : chosen.getFirst();
        return new StackSelection(rendered, top != null ? top.getClassName() : null,
                top != null ? top.getLineNumber() : null);
    }

    private String render(List<String> lines) {
        return lines.stream().collect(Collectors.joining(System.lineSeparator()));
    }

    private String sanitize(String input) {
        if (!desensitize || !StringUtils.hasText(input)) {
            return input;
        }
        String masked = PHONE_PATTERN.matcher(input).replaceAll("***");
        masked = ID_PATTERN.matcher(masked).replaceAll("***");
        masked = EMAIL_PATTERN.matcher(masked).replaceAll("***");
        return masked;
    }

    private List<String> parseAllowedPackages(String allowed) {
        if (!StringUtils.hasText(allowed)) {
            return List.of();
        }
        return Arrays.stream(allowed.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    private record StackSelection(List<String> renderedLines, String topClassName, Integer topLineNumber) {
    }
}
