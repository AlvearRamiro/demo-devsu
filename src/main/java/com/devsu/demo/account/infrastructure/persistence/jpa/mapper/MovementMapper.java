package com.devsu.demo.account.infrastructure.persistence.jpa.mapper;

import com.devsu.demo.account.domain.model.Movement;
import com.devsu.demo.account.infrastructure.persistence.jpa.entity.MovementEntity;

public final class MovementMapper {

    private MovementMapper() {
    }

    public static MovementEntity toEntity(Movement movement) {
        return new MovementEntity(
                movement.id(), movement.accountId(), movement.date(), movement.type(), movement.amount(),
                movement.balance());
    }

    public static Movement toDomain(MovementEntity entity) {
        return new Movement(
                entity.getId(), entity.getAccountId(), entity.getDate(), entity.getAmount(), entity.getBalance());
    }
}
