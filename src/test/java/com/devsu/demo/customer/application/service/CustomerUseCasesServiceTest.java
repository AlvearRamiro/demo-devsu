package com.devsu.demo.customer.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.customer.application.cqrs.command.CreateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.command.PersonCommandData;
import com.devsu.demo.customer.application.cqrs.command.UpdateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.query.ListCustomersQuery;
import com.devsu.demo.customer.application.dto.CustomerPage;
import com.devsu.demo.customer.application.exception.CustomerNotFoundException;
import com.devsu.demo.customer.application.port.out.CustomerRepositoryPort;
import com.devsu.demo.customer.application.usecase.CustomerUseCases;
import com.devsu.demo.customer.domain.enums.CustomerStatus;
import com.devsu.demo.customer.domain.enums.Gender;
import com.devsu.demo.customer.domain.model.Customer;
import com.devsu.demo.customer.domain.valueobject.RawPassword;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CustomerUseCasesServiceTest {

    private final InMemoryCustomers customers = new InMemoryCustomers();
    private final CustomerUseCases service =
            new CustomerUseCasesService(customers, password -> "hash-of-" + password.value(), customerId -> { });

    @Test
    void createStoresAnActiveCustomerWithTheHashedPassword() {
        Customer created = service.create(new CreateCustomerCommand(detailsFor("Ana"), new RawPassword("password-1")));

        assertThat(customers.findById(created.id())).contains(created);
        assertThat(created.status()).isEqualTo(CustomerStatus.ACTIVE);
        assertThat(created.passwordHash()).isEqualTo("hash-of-password-1");
    }

    @Test
    void updateKeepsIdentifiersAndPasswordWhenNoNewPasswordIsGiven() {
        Customer created = service.create(new CreateCustomerCommand(detailsFor("Ana"), new RawPassword("password-1")));

        Customer updated = service.update(new UpdateCustomerCommand(
                created.id(), detailsFor("Ana Maria"), Optional.empty(), CustomerStatus.INACTIVE));

        assertThat(updated.person().id()).isEqualTo(created.person().id());
        assertThat(updated.person().name()).isEqualTo("Ana Maria");
        assertThat(updated.passwordHash()).isEqualTo(created.passwordHash());
        assertThat(updated.status()).isEqualTo(CustomerStatus.INACTIVE);
    }

    @Test
    void updateReplacesThePasswordWhenGiven() {
        Customer created = service.create(new CreateCustomerCommand(detailsFor("Ana"), new RawPassword("password-1")));

        Customer updated = service.update(new UpdateCustomerCommand(
                created.id(), detailsFor("Ana"), Optional.of(new RawPassword("password-2")), CustomerStatus.ACTIVE));

        assertThat(updated.person().id()).isEqualTo(created.person().id());
        assertThat(updated.person().name()).isEqualTo("Ana");
        assertThat(updated.passwordHash()).isEqualTo("hash-of-password-2");
        assertThat(updated.status()).isEqualTo(CustomerStatus.ACTIVE);
    }

    @Test
    void listReturnsEveryCustomer() {
        for (String name : List.of("Ana", "Luis", "Maria", "Pedro", "Sofia")) {
            service.create(new CreateCustomerCommand(detailsFor(name), new RawPassword("password-1")));
        }

        CustomerPage page = service.list(new ListCustomersQuery(0, 20));

        assertThat(page.items()).hasSize(5);
        assertThat(page.totalItems()).isEqualTo(5);
    }

    @Test
    void deleteRemovesTheCustomer() {
        Customer created = service.create(new CreateCustomerCommand(detailsFor("Ana"), new RawPassword("password-1")));

        service.delete(created.id());

        assertThatThrownBy(() -> service.get(created.id())).isInstanceOf(CustomerNotFoundException.class);
        assertThatThrownBy(() -> service.delete(created.id())).isInstanceOf(CustomerNotFoundException.class);
    }

    private static PersonCommandData detailsFor(String name) {
        return new PersonCommandData("0912345678", name, Gender.FEMALE, 30, "Main St 1", "+593999999999");
    }

    private static class InMemoryCustomers implements CustomerRepositoryPort {

        private final Map<UUID, Customer> stored = new HashMap<>();

        @Override
        public void save(Customer customer) {
            stored.put(customer.id(), customer);
        }

        @Override
        public Optional<Customer> findById(UUID customerId) {
            return Optional.ofNullable(stored.get(customerId));
        }

        @Override
        public CustomerPage findAll(int page, int size) {
            List<Customer> items = stored.values().stream().skip((long) page * size).limit(size).toList();
            return new CustomerPage(page, size, stored.size(), items);
        }

        @Override
        public void deleteById(UUID customerId) {
            stored.remove(customerId);
        }
    }
}
