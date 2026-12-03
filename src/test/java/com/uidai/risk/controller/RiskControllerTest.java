package com.uidai.risk.controller;

import com.uidai.risk.model.InitiateRequest;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.service.AuditService;
import com.uidai.risk.service.RiskIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RiskController.class)
class RiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RiskIngestionService ingestionService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(authorities = "SCOPE_write:risk_test")
    void initiate_returns202() throws Exception {
        RiskTransaction txn = new RiskTransaction();
        txn.setTransactionId("test-txn-id");
        txn.setStatus(RiskTransaction.Status.PENDING);

        when(ingestionService.initiate(any(InitiateRequest.class))).thenReturn(txn);

        String json = """
                {
                  "partner_id": "PARTNER_001",
                  "aadhaar_number": "123456789012",
                  "callback_url": "https://example.com/cb"
                }
                """;

        mockMvc.perform(post("/api/v1/risk-score/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.transactionId").value("test-txn-id"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser
    void audit_returnsTransaction() throws Exception {
        RiskTransaction txn = new RiskTransaction();
        txn.setTransactionId("txn-999");
        txn.setPartnerId("PARTNER_001");
        txn.setStatus(RiskTransaction.Status.COMPLETED);
        txn.setRiskScore(75);

        when(auditService.getCurrentPartnerId()).thenReturn("PARTNER_001");
        when(auditService.getTransaction("txn-999", "PARTNER_001")).thenReturn(txn);

        mockMvc.perform(get("/api/v1/risk-score/audit/txn-999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("txn-999"))
                .andExpect(jsonPath("$.riskScore").value(75));
    }
}