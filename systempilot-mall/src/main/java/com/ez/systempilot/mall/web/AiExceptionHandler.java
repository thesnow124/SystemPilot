package com.ez.systempilot.mall.web;

import java.util.HashMap;
import java.util.Map;

import com.ez.systempilot.starter.analysis.AnalysisRequest;
import com.ez.systempilot.starter.analysis.AnalysisResult;
import com.ez.systempilot.starter.analysis.AnalysisService;
import com.ez.systempilot.starter.analysis.StackContextCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 统一捕获异常并调用 SDK 诊断能力，返回诊断结果。
 */
@RestControllerAdvice
public class AiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AiExceptionHandler.class);

    private final StackContextCollector contextCollector;
    private final AnalysisService analysisService;

    public AiExceptionHandler(StackContextCollector contextCollector, AnalysisService analysisService) {
        this.contextCollector = contextCollector;
        this.analysisService = analysisService;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handle(Exception ex, HttpServletRequest request) {
        AnalysisRequest req = contextCollector.collect(ex);
        AnalysisResult diagnosis = analysisService.analyze("mall-" + System.currentTimeMillis(), req);
        log.info("AI 诊断完成, summary={}, tech={}", truncate(diagnosis.getSummary()),
                truncate(diagnosis.getTechRootCause()));
        Map<String, Object> body = new HashMap<>();
        body.put("message", ex.getMessage());
        body.put("aiDiagnosis", diagnosis);
        if (request != null) {
            body.put("endpoint", request.getRequestURI());
            body.put("method", request.getMethod());
        }
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 120 ? value : value.substring(0, 120) + "...";
    }
}
