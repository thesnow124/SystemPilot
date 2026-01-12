package com.ez.systempilot.detective.service;

import com.ez.systempilot.detective.model.InvestigationRecord;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.store.InvestigationStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class InvestigationRunner {

    private static final Logger log = LoggerFactory.getLogger(InvestigationRunner.class);

    private final InvestigationStore store;
    private final AiInvestigationService aiInvestigationService;

    public InvestigationRunner(InvestigationStore store, AiInvestigationService aiInvestigationService) {
        this.store = store;
        this.aiInvestigationService = aiInvestigationService;
    }

    @Async("investigationTaskExecutor")
    public void run(String requestId, InvestigationRequest request) {
        InvestigationRecord record = store.find(requestId).orElse(null);
        if (record == null) {
            log.warn("调查任务不存在: requestId={}", requestId);
            return;
        }
        record.markProcessing();
        try {
            record.markDone(aiInvestigationService.investigate(requestId, request));
            log.info("调查完成: requestId={}, status={}", requestId, record.status());
        } catch (Exception ex) {
            log.warn("调查执行失败: requestId={}, message={}", requestId, ex.getMessage());
            record.markFailed(ex.getMessage());
        } finally {
            store.save(record);
        }
    }
}
