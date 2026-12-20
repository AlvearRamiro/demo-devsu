package com.devsu.demo.account.infrastructure.messaging.kafka.dto;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record CustomerDeactivatedMessage(UUID customerId, Instant occurredAt) {

    public CustomerDeactivatedMessage {
        Objects.requireNonNull(customerId, "customerId is required");
    }
}
