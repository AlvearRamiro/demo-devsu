package com.devsu.demo.account.presentation.rest.controller;

import com.devsu.demo.account.application.cqrs.query.ListAccountsQuery;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.application.usecase.AccountUseCases;
import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.presentation.rest.generated.AccountsApi;
import com.devsu.demo.account.presentation.rest.generated.model.AccountPageResponse;
import com.devsu.demo.account.presentation.rest.generated.model.AccountResponse;
import com.devsu.demo.account.presentation.rest.generated.model.CreateAccountRequest;
import com.devsu.demo.account.presentation.rest.generated.model.UpdateAccountRequest;
import com.devsu.demo.account.presentation.rest.mapper.AccountRestMapper;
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
class AccountController implements AccountsApi {

    private final AccountUseCases accountUseCases;

    AccountController(AccountUseCases accountUseCases) {
        this.accountUseCases = accountUseCases;
    }

    @Override
    public ResponseEntity<AccountResponse> createAccount(CreateAccountRequest request) {
        Account account = accountUseCases.create(AccountRestMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(PATH_CREATE_ACCOUNT + "/" + account.id()))
                .body(AccountRestMapper.toResponse(account));
    }

    @Override
    public ResponseEntity<AccountResponse> getAccount(UUID accountId) {
        return ResponseEntity.ok(AccountRestMapper.toResponse(accountUseCases.get(accountId)));
    }

    @Override
    public ResponseEntity<AccountPageResponse> listAccounts(String customerId, Integer page, Integer size) {
        int pageNumber = Paging.page(page);
        int pageSize = Paging.size(size);
        Optional<UUID> customer = QueryParameters.uuid(customerId);
        if (customerId != null && customer.isEmpty()) {
            return ResponseEntity.ok(AccountRestMapper.toResponse(new AccountPage(pageNumber, pageSize, 0, List.of())));
        }
        return ResponseEntity.ok(AccountRestMapper.toResponse(accountUseCases.list(new ListAccountsQuery(customer, pageNumber, pageSize))));
    }

    @Override
    public ResponseEntity<AccountResponse> updateAccount(UUID accountId, UpdateAccountRequest request) {
        Account account = accountUseCases.update(AccountRestMapper.toCommand(accountId, request));
        return ResponseEntity.ok(AccountRestMapper.toResponse(account));
    }
}
