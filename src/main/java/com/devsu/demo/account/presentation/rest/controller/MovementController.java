package com.devsu.demo.account.presentation.rest.controller;

import com.devsu.demo.account.application.cqrs.query.ListMovementsQuery;
import com.devsu.demo.account.application.dto.MovementPage;
import com.devsu.demo.account.application.usecase.MovementUseCases;
import com.devsu.demo.account.domain.model.Movement;
import com.devsu.demo.account.presentation.rest.generated.MovementsApi;
import com.devsu.demo.account.presentation.rest.generated.model.CreateMovementRequest;
import com.devsu.demo.account.presentation.rest.generated.model.MovementPageResponse;
import com.devsu.demo.account.presentation.rest.generated.model.MovementResponse;
import com.devsu.demo.account.presentation.rest.mapper.MovementRestMapper;
import com.devsu.demo.shared.presentation.rest.Paging;
import com.devsu.demo.shared.presentation.rest.QueryParameters;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** Routes and validation come from {@code api/accounts.yaml}. */
@RestController
class MovementController implements MovementsApi {

    private final MovementUseCases movementUseCases;

    MovementController(MovementUseCases movementUseCases) {
        this.movementUseCases = movementUseCases;
    }

    @Override
    public ResponseEntity<MovementResponse> createMovement(CreateMovementRequest request) {
        Movement movement = movementUseCases.create(MovementRestMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(PATH_CREATE_MOVEMENT + "/" + movement.id()))
                .body(MovementRestMapper.toResponse(movement));
    }

    @Override
    public ResponseEntity<MovementResponse> getMovement(UUID movementId) {
        return ResponseEntity.ok(MovementRestMapper.toResponse(movementUseCases.get(movementId)));
    }

    @Override
    public ResponseEntity<MovementPageResponse> listMovements(String accountId, Integer page, Integer size) {
        int pageNumber = Paging.page(page);
        int pageSize = Paging.size(size);
        Optional<UUID> account = QueryParameters.uuid(accountId);
        if (accountId != null && account.isEmpty()) {
            return ResponseEntity.ok(MovementRestMapper.toResponse(new MovementPage(pageNumber, pageSize, 0, List.of())));
        }
        return ResponseEntity.ok(MovementRestMapper.toResponse(movementUseCases.list(new ListMovementsQuery(account, pageNumber, pageSize))));
    }
}
