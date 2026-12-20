package com.devsu.demo.account.application.cqrs.query;

import java.util.Optional;
import java.util.UUID;

public record ListAccountsQuery(Optional<UUID> customerId, int page, int size) {
}
