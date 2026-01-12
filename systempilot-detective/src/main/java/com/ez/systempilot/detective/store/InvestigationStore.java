package com.ez.systempilot.detective.store;

import java.util.Optional;

import com.ez.systempilot.detective.model.InvestigationRecord;
import com.ez.systempilot.detective.model.InvestigationRequest;

public interface InvestigationStore {

    InvestigationRecord create(String requestId, InvestigationRequest request);

    Optional<InvestigationRecord> find(String requestId);

    void save(InvestigationRecord record);
}
