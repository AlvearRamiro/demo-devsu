package com.devsu.demo.account.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.account.application.cqrs.command.CreateMovementCommand;
import com.devsu.demo.account.application.cqrs.query.ListMovementsQuery;
import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.application.dto.MovementPage;
import com.devsu.demo.account.application.exception.AccountNotFoundException;
import com.devsu.demo.account.application.exception.MovementNotFoundException;
import com.devsu.demo.account.application.port.out.AccountRepositoryPort;
import com.devsu.demo.account.application.port.out.MovementRepositoryPort;
import com.devsu.demo.account.application.usecase.MovementUseCases;
import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import com.devsu.demo.account.domain.exception.InsufficientBalanceException;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.domain.model.Movement;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MovementUseCasesServiceTest {

    private final InMemoryAccounts accounts = new InMemoryAccounts();
    private final InMemoryMovements movements = new InMemoryMovements();
    private final MovementUseCases service =
            new MovementUseCasesService(movements, accounts);

    @Test
    void aMovementChangesTheBalanceAndRemembersIt() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("2000.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());
        accounts.save(account);

        Instant before = Instant.now();
        Movement withdrawal = service.create(new CreateMovementCommand(account.id(), new BigDecimal("-575.00")));

        assertThat(withdrawal.balance()).isEqualByComparingTo("1425");
        assertThat(accounts.findById(account.id()).orElseThrow().balance()).isEqualByComparingTo("1425");
        assertThat(service.get(withdrawal.id())).isEqualTo(withdrawal);
    }

    @Test
    void aRejectedMovementChangesNothing() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("100.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());
        accounts.save(account);

        assertThatThrownBy(() -> service.create(new CreateMovementCommand(account.id(), new BigDecimal("-100.01"))))
                .isInstanceOf(InsufficientBalanceException.class);

        assertThat(accounts.findById(account.id()).orElseThrow().balance()).isEqualByComparingTo("100");
        assertThat(movements.stored).isEmpty();
    }

    @Test
    void checksTheAmountBeforeLookingForTheAccount() {
        assertThatThrownBy(() -> service.create(new CreateMovementCommand(UUID.randomUUID(), BigDecimal.ZERO)))
                .isInstanceOf(InvalidMovementException.class);
    }

    @Test
    void rejectsAnAccountThatDoesNotExist() {
        assertThatThrownBy(() -> service.create(new CreateMovementCommand(UUID.randomUUID(), BigDecimal.TEN)))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void getRejectsAMovementThatDoesNotExist() {
        assertThatThrownBy(() -> service.get(UUID.randomUUID())).isInstanceOf(MovementNotFoundException.class);
    }

    @Test
    void listFiltersByAccount() {
        Account ana = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("100.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());
        Account luis = new Account(UUID.randomUUID(), "225487", AccountType.SAVINGS, new BigDecimal("100.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());
        accounts.save(ana);
        service.create(new CreateMovementCommand(ana.id(), BigDecimal.ONE));
        service.create(new CreateMovementCommand(ana.id(), BigDecimal.ONE));

        accounts.save(luis);
        service.create(new CreateMovementCommand(luis.id(), BigDecimal.ONE));

        assertThat(service.list(new ListMovementsQuery(Optional.of(ana.id()), 0, 20)).totalItems()).isEqualTo(2);
        assertThat(service.list(new ListMovementsQuery(Optional.of(luis.id()), 0, 20)).totalItems()).isEqualTo(1);
        assertThat(service.list(new ListMovementsQuery(Optional.empty(), 0, 20)).totalItems()).isEqualTo(3);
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
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Account> findAllByCustomerForUpdate(UUID customerId) {
            throw new UnsupportedOperationException();
        }
    }

    private static class InMemoryMovements implements MovementRepositoryPort {

        private final List<Movement> stored = new ArrayList<>();

        @Override
        public void save(Movement movement) {
            stored.add(movement);
        }

        @Override
        public Optional<Movement> findById(UUID movementId) {
            return stored.stream().filter(movement -> movement.id().equals(movementId)).findFirst();
        }

        @Override
        public MovementPage findAll(Optional<UUID> accountId, int page, int size) {
            List<Movement> matching = stored.stream()
                    .filter(movement -> accountId.map(movement.accountId()::equals).orElse(true))
                    .toList();
            return new MovementPage(page, size, matching.size(), matching);
        }
    }
}
