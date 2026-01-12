package com.ez.systempilot.detective.store;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.ez.systempilot.detective.model.InvestigationRecord;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class InMemoryInvestigationStore implements InvestigationStore {

    private static final Logger log = LoggerFactory.getLogger(InMemoryInvestigationStore.class);

    private final Map<String, InvestigationRecord> records = new ConcurrentHashMap<>();

    @Override
    public InvestigationRecord create(String requestId, InvestigationRequest request) {
        InvestigationRecord record = new InvestigationRecord(requestId, request, InvestigationStatus.QUEUED);
        records.put(requestId, record);
        log.info("创建调查任务: requestId={}, question={}", requestId, request.question());
        return record;
    }

    @Override
    public Optional<InvestigationRecord> find(String requestId) {
        return Optional.ofNullable(records.get(requestId));
    }

    @Override
    public void save(InvestigationRecord record) {
        records.put(record.requestId(), record);
    }
}
