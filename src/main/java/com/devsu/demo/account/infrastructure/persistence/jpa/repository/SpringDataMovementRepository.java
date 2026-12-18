package com.devsu.demo.account.infrastructure.persistence.jpa.repository;

import com.devsu.demo.account.infrastructure.persistence.jpa.entity.MovementEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMovementRepository extends JpaRepository<MovementEntity, UUID> {

    Page<MovementEntity> findAllByAccountId(UUID accountId, Pageable pageable);
}
