package com.devsu.demo.account.application.cqrs.command;

import com.devsu.demo.account.domain.enums.AccountType;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountCommand(UUID customerId, String accountNumber, AccountType type, BigDecimal initialBalance) {
}
