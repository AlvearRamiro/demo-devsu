package com.devsu.demo.account.application.usecase;

import com.devsu.demo.account.application.command.CreateAccountCommand;
import com.devsu.demo.account.application.command.UpdateAccountCommand;
import com.devsu.demo.account.application.query.AccountPage;
import com.devsu.demo.account.domain.model.Account;
import java.util.Optional;
import java.util.UUID;

public interface AccountUseCases {

    Account create(CreateAccountCommand command);

    Account get(UUID accountId);

    AccountPage list(Optional<UUID> customerId, int page, int size);

    Account update(UpdateAccountCommand command);
}
