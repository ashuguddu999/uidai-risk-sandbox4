package com.uidai.risk.repository;

import com.uidai.risk.model.RiskTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RiskTransactionRepository extends JpaRepository<RiskTransaction, String> {
    Optional<RiskTransaction> findByTransactionIdAndPartnerId(String transactionId, String partnerId);
}