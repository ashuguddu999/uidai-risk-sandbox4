package com.uidai.risk.service;

import com.uidai.risk.kafka.MockKafka;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.repository.RiskTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskEvaluationWorkerTest {

    @Mock
    private MockKafka kafka;

    @Mock
    private RiskTransactionRepository repository;

    @InjectMocks
    private RiskEvaluationWorker worker;

    private RiskTransaction pendingTxn;

    @BeforeEach
    void setUp() {
        pendingTxn = new RiskTransaction();
        pendingTxn.setTransactionId("txn-worker-1");
        pendingTxn.setPartnerId("PARTNER_001");
        pendingTxn.setStatus(RiskTransaction.Status.PENDING);
        pendingTxn.setCallbackUrl("https://httpbin.org/status/200");
    }

    @Test
    void processEvent_pending_updatesToCompletedWithScore() {
        when(repository.findById("txn-worker-1")).thenReturn(Optional.of(pendingTxn));
        when(repository.save(any(RiskTransaction.class))).thenAnswer(i -> i.getArgument(0));

        worker.processEvent(pendingTxn);

        ArgumentCaptor<RiskTransaction> captor = ArgumentCaptor.forClass(RiskTransaction.class);
        verify(repository).save(captor.capture());

        RiskTransaction saved = captor.getValue();
        assertEquals(RiskTransaction.Status.COMPLETED, saved.getStatus());
        assertNotNull(saved.getRiskScore());
        assertTrue(saved.getRiskScore() >= 1 && saved.getRiskScore() <= 100);
    }

    @Test
    void processEvent_alreadyCompleted_skipsUpdate_idempotency() {
        pendingTxn.setStatus(RiskTransaction.Status.COMPLETED);
        when(repository.findById("txn-worker-1")).thenReturn(Optional.of(pendingTxn));

        worker.processEvent(pendingTxn);

        verify(repository, never()).save(any());
    }

    @Test
    void processEvent_notFound_skips() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        RiskTransaction event = new RiskTransaction();
        event.setTransactionId("missing");

        worker.processEvent(event);

        verify(repository, never()).save(any());
    }
}