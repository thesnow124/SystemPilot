package com.ez.systempilot.detective.api;

import com.ez.systempilot.detective.model.InvestigationRecord;
import com.ez.systempilot.detective.model.InvestigationStatus;

public record InvestigationResponse(
        String requestId,
        InvestigationStatus status,
        Object result,
        String error) {

    public static InvestigationResponse fromRecord(InvestigationRecord record) {
        return new InvestigationResponse(record.requestId(), record.status(), record.result(), record.error());
    }
}
