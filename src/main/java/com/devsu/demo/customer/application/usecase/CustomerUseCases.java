package com.devsu.demo.customer.application.usecase;

import com.devsu.demo.customer.application.cqrs.command.CreateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.command.UpdateCustomerCommand;
import com.devsu.demo.customer.application.cqrs.query.ListCustomersQuery;
import com.devsu.demo.customer.application.dto.CustomerPage;
import com.devsu.demo.customer.domain.model.Customer;
import java.util.UUID;

public interface CustomerUseCases {

    Customer create(CreateCustomerCommand command);

    Customer get(UUID customerId);

    CustomerPage list(ListCustomersQuery query);

    Customer update(UpdateCustomerCommand command);

    void delete(UUID customerId);
}
