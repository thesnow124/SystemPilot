package com.ez.systempilot.diagnosis;

import java.util.HashMap;
import java.util.Map;

import com.ez.systempilot.order.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final DiagnosisContextCollector contextCollector;
    private final AiDoctorService aiDoctorService;

    public GlobalExceptionHandler(DiagnosisContextCollector contextCollector, AiDoctorService aiDoctorService) {
        this.contextCollector = contextCollector;
        this.aiDoctorService = aiDoctorService;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        HttpStatus status = "USER_NOT_FOUND".equals(ex.getCode()) ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return buildErrorResponse(status, ex.getCode(), ex.getMessage(), ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", ex.getMessage(), ex);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String code, String msg,
            Exception ex) {
        DiagnosisContext context = contextCollector.collect(ex);
        AiDiagnosisResult diagnosis = aiDoctorService.diagnose(context);
        Map<String, Object> body = new HashMap<>();
        body.put("code", code);
        body.put("msg", msg);
        body.put("aiDiagnosis", diagnosis);
        return ResponseEntity.status(status).body(body);
    }
}
