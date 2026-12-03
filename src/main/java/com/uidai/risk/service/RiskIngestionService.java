package com.uidai.risk.service;

import com.uidai.risk.kafka.MockKafka;
import com.uidai.risk.model.InitiateRequest;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.repository.RiskTransactionRepository;
import com.uidai.risk.util.AadhaarMasker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class RiskIngestionService {

    private final RiskTransactionRepository repository;
    private final MockKafka kafka;

    public RiskIngestionService(RiskTransactionRepository repository, MockKafka kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Transactional
    public RiskTransaction initiate(InitiateRequest request) {
        RiskTransaction txn = new RiskTransaction();
        txn.setPartnerId(request.getPartnerId());
        txn.setMaskedAadhaar(AadhaarMasker.mask(request.getAadhaarNumber()));
        txn.setCallbackUrl(request.getCallbackUrl());
        txn.setDeviceData(request.getDeviceData());
        txn.setStatus(RiskTransaction.Status.PENDING);

        RiskTransaction saved = repository.save(txn);

        // Publish Kafka event ONLY after transaction commits
        // This fixes the "stuck in PENDING" race condition
        String txnId = saved.getTransactionId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // Re-fetch a clean copy to publish
                repository.findById(txnId).ifPresent(kafka::publish);
                System.out.println("[Ingestion] Transaction committed, event published: " + txnId);
            }
        });

        return saved;
    }
}