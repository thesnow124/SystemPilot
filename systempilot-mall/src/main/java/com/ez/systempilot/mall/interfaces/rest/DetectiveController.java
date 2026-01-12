package com.ez.systempilot.mall.interfaces.rest;

import java.util.List;
import java.util.UUID;

import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.service.AiInvestigationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 主动问答入口：将业务问题交给 SDK 的侦探能力处理，返回结构化回答。
 */
@RestController
@RequestMapping("/api/detective")
@Validated
public class DetectiveController {

    private final AiInvestigationService aiInvestigationService;

    public DetectiveController(AiInvestigationService aiInvestigationService) {
        this.aiInvestigationService = aiInvestigationService;
    }

    @PostMapping("/ask")
    public ResponseEntity<InvestigationResult> ask(@RequestBody @Validated AskRequest request) {
        String requestId = "ask-" + UUID.randomUUID();
        InvestigationRequest invReq = new InvestigationRequest(request.question, request.traceId, request.userId,
                request.hints);
        InvestigationResult result = aiInvestigationService.investigate(requestId, invReq);
        System.out.println(result);
        return ResponseEntity.ok(result);
    }

    public record AskRequest(
            @NotBlank String question,
            String traceId,
            Long userId,
            List<String> hints) {
    }
}
