package com.ez.systempilot.detective.model;

import java.time.Instant;
import java.util.Objects;

public class InvestigationRecord {

    private final String requestId;
    private final InvestigationRequest request;
    private volatile InvestigationStatus status;
    private volatile InvestigationResult result;
    private volatile String error;
    private final Instant createdAt;
    private volatile Instant updatedAt;

    public InvestigationRecord(String requestId, InvestigationRequest request, InvestigationStatus status) {
        this.requestId = Objects.requireNonNull(requestId, "requestId must not be null");
        this.request = Objects.requireNonNull(request, "request must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String requestId() {
        return requestId;
    }

    public InvestigationRequest request() {
        return request;
    }

    public InvestigationStatus status() {
        return status;
    }

    public InvestigationResult result() {
        return result;
    }

    public String error() {
        return error;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public synchronized void markProcessing() {
        updateStatus(InvestigationStatus.PROCESSING);
    }

    public synchronized void markDone(InvestigationResult result) {
        this.result = result;
        updateStatus(InvestigationStatus.DONE);
    }

    public synchronized void markFailed(String error) {
        this.error = error;
        updateStatus(InvestigationStatus.FAILED);
    }

    private void updateStatus(InvestigationStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus, "newStatus must not be null");
        this.updatedAt = Instant.now();
    }
}
