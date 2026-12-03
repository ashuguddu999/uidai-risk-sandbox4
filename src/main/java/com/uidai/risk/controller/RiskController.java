package com.uidai.risk.controller;

import com.uidai.risk.model.InitiateRequest;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.service.RiskIngestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/risk-score")
public class RiskController {

    private final RiskIngestionService ingestionService;
    private final com.uidai.risk.service.AuditService auditService;

    public RiskController(RiskIngestionService ingestionService, com.uidai.risk.service.AuditService auditService) {
        this.ingestionService = ingestionService;
        this.auditService = auditService;
    }

    @PostMapping("/initiate")
    public ResponseEntity<Map<String, String>> initiate(@Valid @RequestBody InitiateRequest request) {
        RiskTransaction txn = ingestionService.initiate(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "transactionId", txn.getTransactionId(),
                        "status", "PENDING",
                        "message", "Risk evaluation requested"
                ));
    }

    @GetMapping("/audit/{transactionId}")
    public ResponseEntity<RiskTransaction> audit(@PathVariable String transactionId) {
        String partnerId = auditService.getCurrentPartnerId();
        // For demo, allow any authenticated; in real use partner from token
        // To properly test IDOR, you can modify getCurrentPartnerId to return different values
        RiskTransaction txn = auditService.getTransaction(transactionId, partnerId);
        return ResponseEntity.ok(txn);
    }
}