package com.ez.systempilot.detective.api;

import java.util.Optional;
import java.util.UUID;

import com.ez.systempilot.detective.model.InvestigationRecord;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationStatus;
import com.ez.systempilot.detective.service.InvestigationRunner;
import com.ez.systempilot.detective.store.InvestigationStore;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pilot")
public class InvestigationController {

    private final InvestigationStore store;
    private final InvestigationRunner runner;

    public InvestigationController(InvestigationStore store, InvestigationRunner runner) {
        this.store = store;
        this.runner = runner;
    }

    @PostMapping("/investigate")
    public ResponseEntity<InvestigationResponse> investigate(@RequestBody @Valid InvestigationRequest request) {
        String requestId = UUID.randomUUID().toString();
        InvestigationRecord record = store.create(requestId, request);
        runner.run(requestId, request);
        return ResponseEntity.accepted()
                .body(new InvestigationResponse(record.requestId(), InvestigationStatus.QUEUED, null, null));
    }

    @GetMapping("/investigate/{requestId}")
    public ResponseEntity<InvestigationResponse> find(@PathVariable String requestId) {
        Optional<InvestigationRecord> recordOpt = store.find(requestId);
        if (recordOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(InvestigationResponse.fromRecord(recordOpt.get()));
    }
}
