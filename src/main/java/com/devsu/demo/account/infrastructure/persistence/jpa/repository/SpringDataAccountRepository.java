package com.devsu.demo.account.infrastructure.persistence.jpa.repository;

import com.devsu.demo.account.infrastructure.persistence.jpa.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface SpringDataAccountRepository extends JpaRepository<AccountEntity, UUID> {

    Page<AccountEntity> findAllByCustomerId(UUID customerId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from AccountEntity account where account.id = :accountId")
    Optional<AccountEntity> findByIdForUpdate(UUID accountId);
}
