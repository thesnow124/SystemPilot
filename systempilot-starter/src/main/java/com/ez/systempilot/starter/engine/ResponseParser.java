package com.ez.systempilot.starter.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

public final class ResponseParser {

    private static final Logger log = LoggerFactory.getLogger(ResponseParser.class);

    private ResponseParser() {
    }

    public static Map<?, ?> parseToMap(String content, ObjectMapper mapper) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        String cleaned = stripFence(content);
        try {
            return mapper.readValue(cleaned, Map.class);
        } catch (Exception e) {
            String extracted = extractJsonBlock(cleaned);
            if (extracted != null) {
                try {
                    return mapper.readValue(extracted, Map.class);
                } catch (Exception ex) {
                    log.warn("Failed to parse AI response after extraction: {}", ex.getMessage());
                    return null;
                }
            }
            log.warn("Failed to parse AI response: {}", e.getMessage());
            // 返回兜底 Map，避免上层直接降级
            return Collections.singletonMap("summary", cleaned);
        }
    }

    private static String stripFence(String content) {
        return content.replaceAll("```json", "").replaceAll("```", "").trim();
    }

    private static String extractJsonBlock(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1).trim();
        }
        return null;
    }
}
