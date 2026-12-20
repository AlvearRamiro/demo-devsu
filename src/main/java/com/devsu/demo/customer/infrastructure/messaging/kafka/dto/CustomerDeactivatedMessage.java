package com.devsu.demo.customer.infrastructure.messaging.kafka.dto;

import java.time.Instant;
import java.util.UUID;

public record CustomerDeactivatedMessage(UUID customerId, Instant occurredAt) {
}
