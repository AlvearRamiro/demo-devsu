package com.devsu.demo.account.application.service;

import com.devsu.demo.account.application.cqrs.command.CreateMovementCommand;
import com.devsu.demo.account.application.cqrs.query.ListMovementsQuery;
import com.devsu.demo.account.application.dto.MovementPage;
import com.devsu.demo.account.application.exception.AccountNotFoundException;
import com.devsu.demo.account.application.exception.MovementNotFoundException;
import com.devsu.demo.account.application.port.out.AccountRepositoryPort;
import com.devsu.demo.account.application.port.out.MovementRepositoryPort;
import com.devsu.demo.account.application.usecase.MovementUseCases;
import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.domain.model.Movement;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class MovementUseCasesService implements MovementUseCases {

    private final MovementRepositoryPort movements;
    private final AccountRepositoryPort accounts;

    public MovementUseCasesService(MovementRepositoryPort movements, AccountRepositoryPort accounts) {
        this.movements = movements;
        this.accounts = accounts;
    }

    @Override
    public Movement create(CreateMovementCommand command) {
        Movement.checkAmount(command.amount());
        Account account = accounts.findByIdForUpdate(command.accountId())
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()));
        Account updated = account.apply(command.amount());
        Movement movement = new Movement(
                UUID.randomUUID(), account.id(), Instant.now(), command.amount(), updated.balance());
        accounts.save(updated);
        movements.save(movement);
        return movement;
    }

    @Override
    @Transactional(readOnly = true)
    public Movement get(UUID movementId) {
        return movements.findById(movementId)
                .orElseThrow(() -> new MovementNotFoundException(movementId));
    }

    @Override
    @Transactional(readOnly = true)
    public MovementPage list(ListMovementsQuery query) {
        return movements.findAll(query.accountId(), query.page(), query.size());
    }
}
