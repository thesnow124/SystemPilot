package com.ez.systempilot.mall.common;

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
 * 业务侧整合 SDK 诊断能力：捕获异常时调用 AI 诊断，返回诊断结果便于排查。
 */
@RestControllerAdvice
public class DiagnosisExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisExceptionHandler.class);

    private final DiagnosisContextCollector contextCollector;
    private final AiDoctorService aiDoctorService;

    public DiagnosisExceptionHandler(DiagnosisContextCollector contextCollector, AiDoctorService aiDoctorService) {
        this.contextCollector = contextCollector;
        this.aiDoctorService = aiDoctorService;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBiz(BusinessException ex) {
        HttpStatus status = switch (ex.getCode()) {
            case "USER_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "STOCK_NOT_ENOUGH", "BALANCE_NOT_ENOUGH", "RISK_DENIED" -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.UNPROCESSABLE_ENTITY;
        };
        return build(status, ex.getCode(), ex.getMessage(), ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", ex.getMessage(), ex);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String code, String msg, Exception ex) {
        DiagnosisContext ctx = contextCollector.collect(ex);
        AiDiagnosisResult diagnosis = aiDoctorService.diagnose(ctx);
        log.info("异常已触发AI诊断: status={}, code={}, summary={}, tech={}", status.value(), code,
                truncate(diagnosis.summary()), truncate(diagnosis.techRootCause()));
        Map<String, Object> body = new HashMap<>();
        body.put("code", code);
        body.put("msg", msg);
        body.put("aiDiagnosis", diagnosis);
        return ResponseEntity.status(status).body(body);
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 150 ? value : value.substring(0, 150) + "...";
    }
}
