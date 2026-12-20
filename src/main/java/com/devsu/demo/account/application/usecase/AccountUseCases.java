package com.devsu.demo.account.application.usecase;

import com.devsu.demo.account.application.cqrs.command.CreateAccountCommand;
import com.devsu.demo.account.application.cqrs.command.DeactivateCustomerAccountsCommand;
import com.devsu.demo.account.application.cqrs.command.UpdateAccountCommand;
import com.devsu.demo.account.application.cqrs.query.ListAccountsQuery;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.domain.model.Account;
import java.util.UUID;

public interface AccountUseCases {

    Account create(CreateAccountCommand command);

    Account get(UUID accountId);

    AccountPage list(ListAccountsQuery query);

    Account update(UpdateAccountCommand command);

    void deactivateCustomerAccounts(DeactivateCustomerAccountsCommand command);
}
