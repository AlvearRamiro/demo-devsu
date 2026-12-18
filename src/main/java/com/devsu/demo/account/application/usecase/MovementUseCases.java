package com.devsu.demo.account.application.usecase;

import com.devsu.demo.account.application.command.CreateMovementCommand;
import com.devsu.demo.account.application.query.MovementPage;
import com.devsu.demo.account.domain.model.Movement;
import java.util.Optional;
import java.util.UUID;

public interface MovementUseCases {

    Movement create(CreateMovementCommand command);

    Movement get(UUID movementId);

    MovementPage list(Optional<UUID> accountId, int page, int size);
}
