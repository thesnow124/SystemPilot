package com.ez.systempilot.mall.web;

import java.util.HashMap;
import java.util.Map;

import com.ez.systempilot.diagnosis.AiDiagnosisResult;
import com.ez.systempilot.diagnosis.AiDoctorService;
import com.ez.systempilot.diagnosis.DiagnosisContext;
import com.ez.systempilot.diagnosis.DiagnosisContextCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private final DiagnosisContextCollector contextCollector;
    private final AiDoctorService aiDoctorService;

    public AiExceptionHandler(DiagnosisContextCollector contextCollector, AiDoctorService aiDoctorService) {
        this.contextCollector = contextCollector;
        this.aiDoctorService = aiDoctorService;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handle(Exception ex) {
        DiagnosisContext ctx = contextCollector.collect(ex);
        AiDiagnosisResult diagnosis = aiDoctorService.diagnose(ctx);
        log.info("AI 诊断完成, summary={}, tech={}", truncate(diagnosis.summary()),
                truncate(diagnosis.techRootCause()));
        Map<String, Object> body = new HashMap<>();
        body.put("message", ex.getMessage());
        body.put("aiDiagnosis", diagnosis);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 120 ? value : value.substring(0, 120) + "...";
    }
}
