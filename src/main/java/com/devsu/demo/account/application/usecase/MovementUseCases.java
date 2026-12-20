package com.devsu.demo.account.application.usecase;

import com.devsu.demo.account.application.cqrs.command.CreateMovementCommand;
import com.devsu.demo.account.application.cqrs.query.ListMovementsQuery;
import com.devsu.demo.account.application.dto.MovementPage;
import com.devsu.demo.account.domain.model.Movement;
import java.util.UUID;

public interface MovementUseCases {

    Movement create(CreateMovementCommand command);

    Movement get(UUID movementId);

    MovementPage list(ListMovementsQuery query);
}
