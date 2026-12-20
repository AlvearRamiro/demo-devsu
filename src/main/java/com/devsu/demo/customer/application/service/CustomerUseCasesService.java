package com.devsu.demo.customer.application.service;

import com.devsu.demo.customer.application.cqrs.command.CreateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.command.UpdateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.query.ListCustomersQuery;
import com.devsu.demo.customer.application.dto.CustomerPage;
import com.devsu.demo.customer.application.exception.CustomerNotFoundException;
import com.devsu.demo.customer.application.mapper.PersonCommandMapper;
import com.devsu.demo.customer.application.port.out.CustomerEventPublisherPort;
import com.devsu.demo.customer.application.port.out.CustomerRepositoryPort;
import com.devsu.demo.customer.application.port.out.PasswordHasherPort;
import com.devsu.demo.customer.application.usecase.CustomerUseCases;
import com.devsu.demo.customer.domain.enums.CustomerStatus;
import com.devsu.demo.customer.domain.model.Customer;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class CustomerUseCasesService implements CustomerUseCases {

    private final CustomerRepositoryPort customers;
    private final PasswordHasherPort passwordHasher;
    private final CustomerEventPublisherPort events;

    public CustomerUseCasesService(
            CustomerRepositoryPort customers, PasswordHasherPort passwordHasher, CustomerEventPublisherPort events) {
        this.customers = customers;
        this.passwordHasher = passwordHasher;
        this.events = events;
    }

    @Override
    public Customer create(CreateCustomerCommand command) {
        Customer customer = new Customer(
                UUID.randomUUID(),
                PersonCommandMapper.toPerson(UUID.randomUUID(), command.person()),
                passwordHasher.hash(command.password()),
                CustomerStatus.ACTIVE);
        customers.save(customer);
        return customer;
    }

    @Override
    @Transactional(readOnly = true)
    public Customer get(UUID customerId) {
        return customers.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerPage list(ListCustomersQuery query) {
        return customers.findAll(query.page(), query.size());
    }

    @Override
    public Customer update(UpdateCustomerCommand command) {
        Customer current = get(command.customerId());
        Customer updated = current.withPersonAndStatus(
                PersonCommandMapper.toPerson(current.person().id(), command.person()), command.status());
        if (command.newPassword().isPresent()) {
            updated = updated.withPasswordHash(passwordHasher.hash(command.newPassword().get()));
        }
        customers.save(updated);
        if (current.status() == CustomerStatus.ACTIVE && updated.status() == CustomerStatus.INACTIVE) {
            events.customerDeactivated(updated.id());
        }
        return updated;
    }

    @Override
    public void delete(UUID customerId) {
        get(customerId);
        customers.deleteById(customerId);
    }
}
