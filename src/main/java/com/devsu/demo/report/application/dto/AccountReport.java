package com.devsu.demo.report.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AccountReport(
        UUID accountId,
        String accountNumber,
        String accountType,
        String accountStatus,
        Instant createdAt,
        BigDecimal initialBalance,
        BigDecimal balance,
        List<MovementReportItem> movements) {

    public AccountReport {
        movements = List.copyOf(movements);
    }

    public AccountReport withMovements(List<MovementReportItem> newMovements) {
        return new AccountReport(accountId, accountNumber, accountType, accountStatus, createdAt, initialBalance,
                balance, newMovements);
    }
}
