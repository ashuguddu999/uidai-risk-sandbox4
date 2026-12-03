package com.uidai.risk.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "risk_transactions", indexes = {
    @Index(name = "idx_partner_txn", columnList = "partner_id, transaction_id"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
public class RiskTransaction {
    @Id
    private String transactionId = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String partnerId;

    private String maskedAadhaar;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    private Integer riskScore;

    private String callbackUrl;

    private String deviceData;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum Status {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}