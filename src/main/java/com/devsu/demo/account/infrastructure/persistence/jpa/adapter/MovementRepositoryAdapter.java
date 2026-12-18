package com.devsu.demo.account.infrastructure.persistence.jpa.adapter;

import com.devsu.demo.account.application.port.out.MovementRepositoryPort;
import com.devsu.demo.account.application.query.MovementPage;
import com.devsu.demo.account.domain.model.Movement;
import com.devsu.demo.account.infrastructure.persistence.jpa.mapper.MovementMapper;
import com.devsu.demo.account.infrastructure.persistence.jpa.repository.SpringDataMovementRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
class MovementRepositoryAdapter implements MovementRepositoryPort {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("date"), Sort.Order.desc("id"));

    private final SpringDataMovementRepository springDataRepository;

    MovementRepositoryAdapter(SpringDataMovementRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void save(Movement movement) {
        springDataRepository.save(MovementMapper.toEntity(movement));
    }

    @Override
    public Optional<Movement> findById(UUID movementId) {
        return springDataRepository.findById(movementId).map(MovementMapper::toDomain);
    }

    @Override
    public MovementPage findAll(Optional<UUID> accountId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, NEWEST_FIRST);
        Page<Movement> result = accountId
                .map(id -> springDataRepository.findAllByAccountId(id, pageable))
                .orElseGet(() -> springDataRepository.findAll(pageable))
                .map(MovementMapper::toDomain);
        return new MovementPage(page, size, result.getTotalElements(), result.getContent());
    }
}
