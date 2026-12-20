package com.devsu.demo.account.application.cqrs.command;

import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import java.util.UUID;

public record UpdateAccountCommand(UUID accountId, AccountType type, AccountStatus status) {
}
