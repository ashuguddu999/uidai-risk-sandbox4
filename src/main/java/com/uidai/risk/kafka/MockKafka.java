package com.uidai.risk.kafka;

import com.uidai.risk.model.RiskTransaction;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class MockKafka {
    private final BlockingQueue<RiskTransaction> topic = new LinkedBlockingQueue<>();

    public void publish(RiskTransaction event) {
        topic.offer(event);
        System.out.println("[Kafka] Published Risk_Evaluation_Requested for txn: " + event.getTransactionId());
    }

    public RiskTransaction consume() throws InterruptedException {
        return topic.take();
    }
}