package com.devsu.demo.report.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MovementReportItem(
        UUID accountId, UUID movementId, Instant date, String type, BigDecimal amount, BigDecimal balance) {
}
