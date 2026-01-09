package com.ez.systempilot.diagnosis;

import java.util.HashMap;
import java.util.Map;

import com.ez.systempilot.order.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 全局异常入口，负责组装AI诊断结果
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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
        log.info("处理异常并调用AI: status={}, code={}, exType={}, top={}#{}", status.value(), code,
                context.exceptionType(), context.topClassName(), context.topLineNumber());
        AiDiagnosisResult diagnosis = aiDoctorService.diagnose(context);
        log.info("附加AI诊断结果: summary={}, tech={}, evidence={}, rawStackLen={}, codeExcerpt={}",
                truncate(diagnosis.summary()), truncate(diagnosis.techRootCause()),
                truncate(diagnosis.dataEvidence()),
                diagnosis.rawStack() == null ? 0 : diagnosis.rawStack().length(),
                diagnosis.codeExcerpt() != null);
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
