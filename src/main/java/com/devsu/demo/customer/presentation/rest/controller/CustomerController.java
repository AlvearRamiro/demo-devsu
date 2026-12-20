package com.devsu.demo.customer.presentation.rest.controller;

import com.devsu.demo.customer.application.cqrs.query.ListCustomersQuery;
import com.devsu.demo.customer.application.usecase.CustomerUseCases;
import com.devsu.demo.customer.domain.model.Customer;
import com.devsu.demo.customer.presentation.rest.generated.CustomersApi;
import com.devsu.demo.customer.presentation.rest.generated.model.CreateCustomerRequest;
import com.devsu.demo.customer.presentation.rest.generated.model.CustomerPageResponse;
import com.devsu.demo.customer.presentation.rest.generated.model.CustomerResponse;
import com.devsu.demo.customer.presentation.rest.generated.model.UpdateCustomerRequest;
import com.devsu.demo.customer.presentation.rest.mapper.CustomerRestMapper;
import com.devsu.demo.shared.presentation.rest.Paging;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RestController;

/** Routes and validation come from {@code api/customers.yaml}. */
@RestController
class CustomerController implements CustomersApi {

    private final CustomerUseCases customerUseCases;

    CustomerController(CustomerUseCases customerUseCases) {
        this.customerUseCases = customerUseCases;
    }

    @Override
    public ResponseEntity<CustomerResponse> createCustomer(CreateCustomerRequest request) {
        Customer customer = customerUseCases.create(CustomerRestMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create(PATH_CREATE_CUSTOMER + "/" + customer.id()))
                .body(CustomerRestMapper.toResponse(customer));
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomer(UUID customerId) {
        return ResponseEntity.ok(CustomerRestMapper.toResponse(customerUseCases.get(customerId)));
    }

    @Override
    public ResponseEntity<CustomerPageResponse> listCustomers(Integer page, Integer size) {
        return ResponseEntity.ok(CustomerRestMapper.toResponse(
                customerUseCases.list(new ListCustomersQuery(Paging.page(page), Paging.size(size)))));
    }

    @Override
    public ResponseEntity<CustomerResponse> updateCustomer(UUID customerId, UpdateCustomerRequest request) {
        Customer customer = customerUseCases.update(CustomerRestMapper.toCommand(customerId, request));
        return ResponseEntity.ok(CustomerRestMapper.toResponse(customer));
    }

    @Override
    @DeleteMapping(PATH_DELETE_CUSTOMER)
    public ResponseEntity<Void> deleteCustomer(UUID customerId) {
        customerUseCases.delete(customerId);
        return ResponseEntity.noContent().build();
    }
}
