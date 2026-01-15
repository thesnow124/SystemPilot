package com.ez.systempilot.starter.analysis;

import com.ez.systempilot.starter.config.AnalysisProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class StackContextCollector {

    private final AnalysisProperties properties;

    public StackContextCollector(AnalysisProperties properties) {
        this.properties = properties;
    }

    public AnalysisRequest collect(Throwable throwable) {
        if (throwable == null) {
            return new AnalysisRequest();
        }
        List<String> filtered = new ArrayList<>();
        String allowed = properties.getStack().getAllowedPackages();
        int maxDepth = Math.max(1, properties.getStack().getMaxDepth());
        for (StackTraceElement element : throwable.getStackTrace()) {
            String line = element.toString();
            if (StringUtils.hasText(allowed) && !line.startsWith(allowed)) {
                continue;
            }
            filtered.add(line);
            if (filtered.size() >= maxDepth) {
                break;
            }
        }
        String filteredStack = String.join(System.lineSeparator(), filtered);
        String message = throwable.getMessage();
        if (!properties.getStack().isDesensitize()) {
            message = throwable.toString();
        }
        return new AnalysisRequest(null, null, null, null, throwable.getClass().getName(), message, filteredStack);
    }
}
