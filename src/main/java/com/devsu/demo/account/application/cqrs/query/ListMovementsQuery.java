package com.devsu.demo.account.application.cqrs.query;

import java.util.Optional;
import java.util.UUID;

public record ListMovementsQuery(Optional<UUID> accountId, int page, int size) {
}
