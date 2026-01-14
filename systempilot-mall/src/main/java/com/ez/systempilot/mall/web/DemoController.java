package com.ez.systempilot.mall.web;

import java.util.List;
import java.util.UUID;

import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.service.AiInvestigationService;
import com.ez.systempilot.mall.service.OrderSimulationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 极简示例：演示接入 systempilot-sdk 的侦探能力，并通过抛出异常触发诊断能力。
 */
@RestController
@RequestMapping("/api/demo")
    @Validated
    public class DemoController {

    private final AiInvestigationService aiInvestigationService;
    private final OrderSimulationService orderSimulationService;

    public DemoController(AiInvestigationService aiInvestigationService, OrderSimulationService orderSimulationService) {
        this.aiInvestigationService = aiInvestigationService;
        this.orderSimulationService = orderSimulationService;
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    @GetMapping("/boom")
    public void boom() {
        // 构造含多次 SQL 校验的失败用例，便于诊断时调用工具
        orderSimulationService.simulateCheckoutFailure();
    }

    @PostMapping("/ask")
    public ResponseEntity<InvestigationResult> ask(@RequestBody @Validated AskRequest request) {
        String requestId = "demo-" + UUID.randomUUID();
        InvestigationRequest investigationRequest = new InvestigationRequest(
                request.question, request.traceId, request.userId, request.hints);
        InvestigationResult result = aiInvestigationService.investigate(requestId, investigationRequest);
        return ResponseEntity.ok(result);
    }

    public static class AskRequest {
        @NotBlank
        public String question;
        public String traceId;
        public Long userId;
        public List<String> hints;
    }
}
