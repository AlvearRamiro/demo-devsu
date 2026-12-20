package com.devsu.demo.account.application.cqrs.command;

import java.util.UUID;

public record DeactivateCustomerAccountsCommand(UUID customerId) {
}
