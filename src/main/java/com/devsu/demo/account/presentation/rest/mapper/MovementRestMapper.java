package com.devsu.demo.account.presentation.rest.mapper;

import com.devsu.demo.account.application.cqrs.command.CreateMovementCommand;
import com.devsu.demo.account.application.dto.MovementPage;
import com.devsu.demo.account.domain.model.Movement;
import com.devsu.demo.account.presentation.rest.generated.model.CreateMovementRequest;
import com.devsu.demo.account.presentation.rest.generated.model.MovementPageResponse;
import com.devsu.demo.account.presentation.rest.generated.model.MovementResponse;
import com.devsu.demo.account.presentation.rest.generated.model.MovementType;
import java.time.ZoneOffset;

public final class MovementRestMapper {

    private MovementRestMapper() {
    }

    public static CreateMovementCommand toCommand(CreateMovementRequest request) {
        return new CreateMovementCommand(request.getAccountId(), request.getAmount());
    }

    public static MovementResponse toResponse(Movement movement) {
        return new MovementResponse()
                .movementId(movement.id())
                .accountId(movement.accountId())
                .date(movement.date().atOffset(ZoneOffset.UTC))
                .type(MovementType.valueOf(movement.type().name()))
                .amount(movement.amount())
                .balance(movement.balance());
    }

    public static MovementPageResponse toResponse(MovementPage page) {
        return new MovementPageResponse()
                .page(page.page())
                .size(page.size())
                .totalItems(page.totalItems())
                .items(page.items().stream().map(MovementRestMapper::toResponse).toList());
    }
}
