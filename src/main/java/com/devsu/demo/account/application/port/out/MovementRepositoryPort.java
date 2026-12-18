package com.devsu.demo.account.application.port.out;

import com.devsu.demo.account.application.query.MovementPage;
import com.devsu.demo.account.domain.model.Movement;
import java.util.Optional;
import java.util.UUID;

public interface MovementRepositoryPort {

    void save(Movement movement);

    Optional<Movement> findById(UUID movementId);

    MovementPage findAll(Optional<UUID> accountId, int page, int size);
}
