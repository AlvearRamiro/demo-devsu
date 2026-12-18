package com.devsu.demo.customer.infrastructure.persistence.jpa.adapter;

import com.devsu.demo.customer.application.exception.CustomerHasAccountsException;
import com.devsu.demo.customer.application.exception.DuplicateIdNumberException;
import com.devsu.demo.customer.application.port.out.CustomerRepositoryPort;
import com.devsu.demo.customer.application.query.CustomerPage;
import com.devsu.demo.customer.domain.model.Customer;
import com.devsu.demo.customer.infrastructure.persistence.jpa.mapper.CustomerMapper;
import com.devsu.demo.customer.infrastructure.persistence.jpa.repository.SpringDataCustomerRepository;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
class CustomerRepositoryAdapter implements CustomerRepositoryPort {

    private static final String UNIQUE_ID_NUMBER_CONSTRAINT = "uk_person_id_number";
    private static final String ACCOUNT_CUSTOMER_FOREIGN_KEY = "fk_account_customer";
    private static final Sort BY_NAME = Sort.by("person.name", "id");

    private final SpringDataCustomerRepository springDataRepository;

    CustomerRepositoryAdapter(SpringDataCustomerRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void save(Customer customer) {
        try {
            springDataRepository.saveAndFlush(CustomerMapper.toEntity(customer));
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, UNIQUE_ID_NUMBER_CONSTRAINT)) {
                throw new DuplicateIdNumberException();
            }
            throw exception;
        }
    }

    @Override
    public Optional<Customer> findById(UUID customerId) {
        return springDataRepository.findById(customerId).map(CustomerMapper::toDomain);
    }

    @Override
    public CustomerPage findAll(int page, int size) {
        Page<Customer> result = springDataRepository.findAll(PageRequest.of(page, size, BY_NAME))
                .map(CustomerMapper::toDomain);
        return new CustomerPage(page, size, result.getTotalElements(), result.getContent());
    }

    @Override
    public void deleteById(UUID customerId) {
        try {
            springDataRepository.deleteById(customerId);
            springDataRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, ACCOUNT_CUSTOMER_FOREIGN_KEY)) {
                throw new CustomerHasAccountsException();
            }
            throw exception;
        }
    }

    private static boolean hasConstraint(DataIntegrityViolationException exception, String constraint) {
        return exception.getCause() instanceof ConstraintViolationException violation
                && constraint.equals(violation.getConstraintName());
    }
}
