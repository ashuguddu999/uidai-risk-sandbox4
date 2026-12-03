package com.uidai.risk.service;

import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.repository.RiskTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private RiskTransactionRepository repository;

    @InjectMocks
    private AuditService auditService;

    @Test
    void getTransaction_samePartner_returnsTransaction() {
        RiskTransaction txn = new RiskTransaction();
        txn.setTransactionId("txn-123");
        txn.setPartnerId("PARTNER_001");
        txn.setStatus(RiskTransaction.Status.COMPLETED);

        when(repository.findByTransactionIdAndPartnerId("txn-123", "PARTNER_001"))
                .thenReturn(Optional.of(txn));

        RiskTransaction result = auditService.getTransaction("txn-123", "PARTNER_001");

        assertEquals("txn-123", result.getTransactionId());
        assertEquals("PARTNER_001", result.getPartnerId());
        verify(repository).findByTransactionIdAndPartnerId("txn-123", "PARTNER_001");
    }

    @Test
    void getTransaction_differentPartner_throwsException_IDORProtection() {
        when(repository.findByTransactionIdAndPartnerId("txn-123", "PARTNER_002"))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> auditService.getTransaction("txn-123", "PARTNER_002"));

        assertTrue(ex.getMessage().contains("not found or access denied"));
        verify(repository).findByTransactionIdAndPartnerId("txn-123", "PARTNER_002");
    }

    @Test
    void getCurrentPartnerId_returnsAuthenticatedPrincipal() {
        var auth = new UsernamePasswordAuthenticationToken("PARTNER_DEMO", null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertEquals("PARTNER_DEMO", auditService.getCurrentPartnerId());

        SecurityContextHolder.clearContext();
    }
}