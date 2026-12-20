package com.devsu.demo.customer.infrastructure.messaging.kafka.adapter;

import com.devsu.demo.customer.application.port.out.CustomerEventPublisherPort;
import com.devsu.demo.customer.infrastructure.messaging.kafka.dto.CustomerDeactivatedMessage;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

@Component
class KafkaCustomerEventPublisher implements CustomerEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaCustomerEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final String topic;

    KafkaCustomerEventPublisher(
            KafkaTemplate<String, String> kafka,
            JsonMapper json,
            @Value("${messaging.topics.customer-deactivated}") String topic) {
        this.kafka = kafka;
        this.json = json;
        this.topic = topic;
    }

    // TODO: implement the transactional outbox pattern so every message is published. Today, if Kafka is down
    // after the commit, the message is lost and the customer's accounts stay active
    @Override
    public void customerDeactivated(UUID customerId) {
        String payload = json.writeValueAsString(new CustomerDeactivatedMessage(customerId, Instant.now()));
        afterCommit(() -> kafka.send(topic, customerId.toString(), payload).whenComplete((result, failure) -> {
            if (failure != null) {
                log.error("Could not publish the deactivation of customer {}", customerId, failure);
            }
        }));
    }

    private static void afterCommit(Runnable send) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            send.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                send.run();
            }
        });
    }
}
