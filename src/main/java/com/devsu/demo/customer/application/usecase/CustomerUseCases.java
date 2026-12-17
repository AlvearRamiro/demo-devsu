package com.devsu.demo.customer.application.usecase;

import com.devsu.demo.customer.application.command.CreateCustomerCommand;
import com.devsu.demo.customer.application.command.UpdateCustomerCommand;
import com.devsu.demo.customer.application.query.CustomerPage;
import com.devsu.demo.customer.domain.model.Customer;
import java.util.UUID;

public interface CustomerUseCases {

    Customer create(CreateCustomerCommand command);

    Customer get(UUID customerId);

    CustomerPage list(int page, int size);

    Customer update(UpdateCustomerCommand command);

    void delete(UUID customerId);
}
