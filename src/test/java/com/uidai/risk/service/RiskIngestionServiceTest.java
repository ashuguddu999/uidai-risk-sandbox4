package com.uidai.risk.service;

import com.uidai.risk.kafka.MockKafka;
import com.uidai.risk.model.InitiateRequest;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.repository.RiskTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskIngestionServiceTest {

    @Mock
    private RiskTransactionRepository repository;

    @Mock
    private MockKafka kafka;

    @InjectMocks
    private RiskIngestionService service;

    private InitiateRequest request;

    @BeforeEach
    void setUp() {
        request = new InitiateRequest();
        request.setPartnerId("PARTNER_001");
        request.setAadhaarNumber("123456789012");
        request.setCallbackUrl("https://partner.com/callback");
        request.setDeviceData("{\"ip\":\"1.2.3.4\"}");
    }

    @Test
    void initiate_savesPendingAndSchedulesKafkaAfterCommit() {
        when(repository.save(any(RiskTransaction.class))).thenAnswer(invocation -> {
            RiskTransaction txn = invocation.getArgument(0);
            return txn;
        });

        // Simulate transaction synchronization being active
        TransactionSynchronizationManager.initSynchronization();
        try {
            RiskTransaction result = service.initiate(request);

            assertNotNull(result.getTransactionId());
            assertEquals("PARTNER_001", result.getPartnerId());
            assertEquals("XXXX-XXXX-9012", result.getMaskedAadhaar());
            assertEquals(RiskTransaction.Status.PENDING, result.getStatus());
            assertEquals("https://partner.com/callback", result.getCallbackUrl());

            verify(repository).save(any(RiskTransaction.class));

            // Trigger afterCommit callbacks
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }

            verify(repository).findById(result.getTransactionId());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}