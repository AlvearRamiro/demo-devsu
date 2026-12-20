package com.devsu.demo.account.application.port.out;

import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.domain.model.Account;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepositoryPort {

    void save(Account account);

    Optional<Account> findById(UUID accountId);

    /** Locks the account until the transaction ends, so two movements cannot change its balance at once. */
    Optional<Account> findByIdForUpdate(UUID accountId);

    AccountPage findAll(Optional<UUID> customerId, int page, int size);

    // Locks the customer's accounts until the transaction ends, so a concurrent movement cannot be overwritten
    List<Account> findAllByCustomerForUpdate(UUID customerId);
}
