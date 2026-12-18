package com.devsu.demo.account.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateMovementCommand(UUID accountId, BigDecimal amount) {
}
