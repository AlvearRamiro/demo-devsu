package com.devsu.demo.account.presentation.rest.mapper;

import com.devsu.demo.account.application.cqrs.command.CreateAccountCommand;
import com.devsu.demo.account.application.cqrs.command.UpdateAccountCommand;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.presentation.rest.generated.model.AccountPageResponse;
import com.devsu.demo.account.presentation.rest.generated.model.AccountResponse;
import com.devsu.demo.account.presentation.rest.generated.model.CreateAccountRequest;
import com.devsu.demo.account.presentation.rest.generated.model.UpdateAccountRequest;
import java.util.UUID;

public final class AccountRestMapper {

    private AccountRestMapper() {
    }

    public static CreateAccountCommand toCommand(CreateAccountRequest request) {
        return new CreateAccountCommand(
                request.getCustomerId(),
                request.getAccountNumber(),
                AccountType.valueOf(request.getType().name()),
                request.getInitialBalance());
    }

    public static UpdateAccountCommand toCommand(UUID accountId, UpdateAccountRequest request) {
        return new UpdateAccountCommand(
                accountId,
                AccountType.valueOf(request.getType().name()),
                AccountStatus.valueOf(request.getStatus().name()));
    }

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse()
                .accountId(account.id())
                .customerId(account.customerId())
                .accountNumber(account.accountNumber())
                .type(com.devsu.demo.account.presentation.rest.generated.model.AccountType.valueOf(account.type().name()))
                .initialBalance(account.initialBalance())
                .balance(account.balance())
                .status(com.devsu.demo.account.presentation.rest.generated.model.AccountStatus.valueOf(account.status().name()));
    }

    public static AccountPageResponse toResponse(AccountPage page) {
        return new AccountPageResponse()
                .page(page.page())
                .size(page.size())
                .totalItems(page.totalItems())
                .items(page.items().stream().map(AccountRestMapper::toResponse).toList());
    }
}
