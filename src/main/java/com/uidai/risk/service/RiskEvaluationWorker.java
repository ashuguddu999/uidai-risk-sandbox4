package com.uidai.risk.service;

import com.uidai.risk.kafka.MockKafka;
import com.uidai.risk.model.RiskTransaction;
import com.uidai.risk.repository.RiskTransactionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class RiskEvaluationWorker {

    private final MockKafka kafka;
    private final RiskTransactionRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ExecutorService retryExecutor = Executors.newFixedThreadPool(5);
    private final Random random = new Random();

    public RiskEvaluationWorker(MockKafka kafka, RiskTransactionRepository repository) {
        this.kafka = kafka;
        this.repository = repository;
    }

    @PostConstruct
    public void startConsumer() {
        Thread consumerThread = new Thread(this::consumeLoop, "risk-worker");
        consumerThread.setDaemon(true);
        consumerThread.start();
        System.out.println("[Worker] Background consumer started");
    }

    private void consumeLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                RiskTransaction event = kafka.consume();
                processEvent(event);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Worker] Consumer interrupted");
                break;
            } catch (Exception e) {
                System.err.println("[Worker] Error processing event: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // package-private for unit testing
    void processEvent(RiskTransaction event) {
        String txnId = event.getTransactionId();
        System.out.println("[Worker] Processing txn: " + txnId);

        // Re-fetch from DB to get latest state (idempotency + visibility)
        RiskTransaction current = repository.findById(txnId).orElse(null);
        if (current == null) {
            System.out.println("[Worker] Transaction not found yet: " + txnId);
            return;
        }
        if (current.getStatus() != RiskTransaction.Status.PENDING) {
            System.out.println("[Worker] Skipping already processed txn: " + txnId + " status=" + current.getStatus());
            return;
        }

        int score = 1 + random.nextInt(100);
        current.setRiskScore(score);
        current.setStatus(RiskTransaction.Status.COMPLETED);
        current.setUpdatedAt(java.time.LocalDateTime.now());
        repository.save(current);

        System.out.println("[Worker] Completed txn: " + txnId + " score=" + score);

        // Send callback with retry (non-blocking)
        sendCallbackWithRetry(current);
    }

    private void sendCallbackWithRetry(RiskTransaction txn) {
        retryExecutor.submit(() -> {
            int maxRetries = 5;
            long delay = 1000;
            for (int i = 0; i < maxRetries; i++) {
                try {
                    ResponseEntity<String> response = restTemplate.postForEntity(
                            txn.getCallbackUrl(),
                            "{\"transactionId\":\"" + txn.getTransactionId() + "\",\"riskScore\":" + txn.getRiskScore() + ",\"status\":\"COMPLETED\"}",
                            String.class
                    );
                    if (response.getStatusCode().is2xxSuccessful()) {
                        System.out.println("[Callback] Success for " + txn.getTransactionId());
                        return;
                    }
                    if (response.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                        System.out.println("[Callback] 503, retrying... " + txn.getTransactionId());
                    }
                } catch (Exception e) {
                    System.out.println("[Callback] Error: " + e.getMessage() + " for " + txn.getTransactionId());
                }
                try {
                    Thread.sleep(delay);
                    delay *= 2;
                } catch (InterruptedException ignored) {
                    return;
                }
            }
            System.out.println("[Callback] Failed after retries: " + txn.getTransactionId());
        });
    }
}