package com.devsu.demo.account.infrastructure.persistence.jpa.mapper;

import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.infrastructure.persistence.jpa.entity.AccountEntity;

public final class AccountMapper {

    private AccountMapper() {
    }

    public static AccountEntity toEntity(Account account) {
        return new AccountEntity(
                account.id(), account.accountNumber(), account.type(), account.initialBalance(), account.balance(),
                account.status(), account.customerId());
    }

    public static Account toDomain(AccountEntity entity) {
        return new Account(
                entity.getId(), entity.getAccountNumber(), entity.getType(), entity.getInitialBalance(),
                entity.getBalance(), entity.getStatus(), entity.getCustomerId());
    }
}
