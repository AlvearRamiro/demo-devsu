package com.devsu.demo.account.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.account.application.cqrs.command.CreateAccountCommand;
import com.devsu.demo.account.application.cqrs.command.UpdateAccountCommand;
import com.devsu.demo.account.application.cqrs.query.ListAccountsQuery;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.application.exception.AccountCustomerNotFoundException;
import com.devsu.demo.account.application.port.out.AccountRepositoryPort;
import com.devsu.demo.account.application.port.out.CustomerLookupPort;
import com.devsu.demo.account.application.usecase.AccountUseCases;
import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import com.devsu.demo.account.domain.model.Account;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccountUseCasesServiceTest {

    private static final UUID ANA = UUID.randomUUID();
    private static final UUID LUIS = UUID.randomUUID();

    private final InMemoryAccounts accounts = new InMemoryAccounts();
    private final KnownCustomers customers = new KnownCustomers(ANA, LUIS);
    private final AccountUseCases service = new AccountUseCasesService(accounts, customers);

    @Test
    void createStoresAnActiveAccount() {
        Account created = service.create(
                new CreateAccountCommand(ANA, "478758", AccountType.SAVINGS, new BigDecimal("2000.00")));

        assertThat(accounts.findById(created.id())).contains(created);
        assertThat(created.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(created.customerId()).isEqualTo(ANA);
        assertThat(created.initialBalance()).isEqualByComparingTo("2000");
        assertThat(created.balance()).isEqualTo(created.initialBalance());
    }

    @Test
    void createRejectsACustomerThatDoesNotExist() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.create(
                new CreateAccountCommand(unknown, "478758", AccountType.SAVINGS, new BigDecimal("10.00"))))
                .isInstanceOf(AccountCustomerNotFoundException.class)
                .hasMessage("Customer " + unknown + " not found");
        assertThat(accounts.findAll(Optional.empty(), 0, 20).items()).isEmpty();
    }

    @Test
    void updateChangesOnlyTypeAndStatus() {
        Account created = service.create(
                new CreateAccountCommand(ANA, "478758", AccountType.SAVINGS, new BigDecimal("2000.00")));

        Account updated = service.update(
                new UpdateAccountCommand(created.id(), AccountType.SAVINGS, AccountStatus.INACTIVE));

        assertThat(updated.type()).isEqualTo(AccountType.SAVINGS);
        assertThat(updated.status()).isEqualTo(AccountStatus.INACTIVE);
        assertThat(updated.accountNumber()).isEqualTo("478758");
        assertThat(updated.initialBalance()).isEqualByComparingTo("2000");
        assertThat(updated.customerId()).isEqualTo(ANA);
        assertThat(accounts.findById(created.id())).contains(updated);
    }

    @Test
    void listFiltersByCustomer() {
        service.create(new CreateAccountCommand(ANA, "478758", AccountType.SAVINGS, BigDecimal.TEN));
        service.create(new CreateAccountCommand(ANA, "225487", AccountType.CHECKING, BigDecimal.TEN));
        service.create(new CreateAccountCommand(LUIS, "495878", AccountType.SAVINGS, BigDecimal.TEN));

        assertThat(service.list(new ListAccountsQuery(Optional.of(ANA), 0, 20)).totalItems()).isEqualTo(2);
        assertThat(service.list(new ListAccountsQuery(Optional.of(LUIS), 0, 20)).totalItems()).isEqualTo(1);
        assertThat(service.list(new ListAccountsQuery(Optional.empty(), 0, 20)).totalItems()).isEqualTo(3);
    }

    private static class InMemoryAccounts implements AccountRepositoryPort {

        private final Map<UUID, Account> stored = new HashMap<>();

        @Override
        public void save(Account account) {
            stored.put(account.id(), account);
        }

        @Override
        public Optional<Account> findById(UUID accountId) {
            return Optional.ofNullable(stored.get(accountId));
        }

        @Override
        public Optional<Account> findByIdForUpdate(UUID accountId) {
            return findById(accountId);
        }

        @Override
        public AccountPage findAll(Optional<UUID> customerId, int page, int size) {
            List<Account> matching = stored.values().stream()
                    .filter(account -> customerId.map(account.customerId()::equals).orElse(true))
                    .toList();
            List<Account> items = matching.stream().skip((long) page * size).limit(size).toList();
            return new AccountPage(page, size, matching.size(), items);
        }

        @Override
        public List<Account> findAllByCustomerForUpdate(UUID customerId) {
            return stored.values().stream().filter(account -> account.customerId().equals(customerId)).toList();
        }
    }

    private static class KnownCustomers implements CustomerLookupPort {

        private final Set<UUID> ids;

        KnownCustomers(UUID... ids) {
            this.ids = Set.of(ids);
        }

        @Override
        public boolean exists(UUID customerId) {
            return ids.contains(customerId);
        }
    }
}
