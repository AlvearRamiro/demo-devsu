package com.devsu.demo.account.application.service;

import com.devsu.demo.account.application.cqrs.command.CreateAccountCommand;
import com.devsu.demo.account.application.cqrs.command.DeactivateCustomerAccountsCommand;
import com.devsu.demo.account.application.cqrs.command.UpdateAccountCommand;
import com.devsu.demo.account.application.cqrs.query.ListAccountsQuery;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.application.exception.AccountCustomerNotFoundException;
import com.devsu.demo.account.application.exception.AccountNotFoundException;
import com.devsu.demo.account.application.port.out.AccountRepositoryPort;
import com.devsu.demo.account.application.port.out.CustomerLookupPort;
import com.devsu.demo.account.application.usecase.AccountUseCases;
import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.model.Account;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class AccountUseCasesService implements AccountUseCases {

    private final AccountRepositoryPort accounts;
    private final CustomerLookupPort customers;

    public AccountUseCasesService(AccountRepositoryPort accounts, CustomerLookupPort customers) {
        this.accounts = accounts;
        this.customers = customers;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Account create(CreateAccountCommand command) {
        if (!customers.exists(command.customerId())) {
            throw new AccountCustomerNotFoundException(command.customerId());
        }
        Account account = new Account(
                UUID.randomUUID(),
                command.accountNumber(),
                command.type(),
                command.initialBalance(),
                AccountStatus.ACTIVE,
                command.customerId());
        accounts.save(account);
        return account;
    }

    @Override
    @Transactional(readOnly = true)
    public Account get(UUID accountId) {
        return accounts.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountPage list(ListAccountsQuery query) {
        return accounts.findAll(query.customerId(), query.page(), query.size());
    }

    @Override
    public Account update(UpdateAccountCommand command) {
        Account updated = accounts.findByIdForUpdate(command.accountId())
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()))
                .withTypeAndStatus(command.type(), command.status());
        accounts.save(updated);
        return updated;
    }

    @Override
    public void deactivateCustomerAccounts(DeactivateCustomerAccountsCommand command) {
        accounts.findAllByCustomerForUpdate(command.customerId()).stream()
                .filter(account -> account.status() == AccountStatus.ACTIVE)
                .map(account -> account.withTypeAndStatus(account.type(), AccountStatus.INACTIVE))
                .forEach(accounts::save);
    }
}
