package com.devsu.demo.customer.application.port.out;

import com.devsu.demo.customer.application.exception.DuplicateIdNumberException;
import com.devsu.demo.customer.application.query.CustomerPage;
import com.devsu.demo.customer.domain.model.Customer;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepositoryPort {

    void save(Customer customer);

    Optional<Customer> findById(UUID customerId);

    CustomerPage findAll(int page, int size);

    void deleteById(UUID customerId);
}
