package com.devsu.demo.account.infrastructure.persistence.jpa.adapter;

import com.devsu.demo.account.application.dto.AccountPage;
import com.devsu.demo.account.application.exception.AccountCustomerNotFoundException;
import com.devsu.demo.account.application.exception.DuplicateAccountNumberException;
import com.devsu.demo.account.application.port.out.AccountRepositoryPort;
import com.devsu.demo.account.domain.model.Account;
import com.devsu.demo.account.infrastructure.persistence.jpa.mapper.AccountMapper;
import com.devsu.demo.account.infrastructure.persistence.jpa.repository.SpringDataAccountRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
class AccountRepositoryAdapter implements AccountRepositoryPort {

    private static final String UNIQUE_ACCOUNT_NUMBER_CONSTRAINT = "uk_account_number";
    private static final String CUSTOMER_FOREIGN_KEY = "fk_account_customer";
    private static final Sort BY_NUMBER = Sort.by("accountNumber");

    private final SpringDataAccountRepository springDataRepository;

    AccountRepositoryAdapter(SpringDataAccountRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void save(Account account) {
        try {
            springDataRepository.saveAndFlush(AccountMapper.toEntity(account));
        } catch (DataIntegrityViolationException exception) {
            String constraint = constraintName(exception);
            if (UNIQUE_ACCOUNT_NUMBER_CONSTRAINT.equals(constraint)) {
                throw new DuplicateAccountNumberException();
            }
            if (CUSTOMER_FOREIGN_KEY.equals(constraint)) {
                throw new AccountCustomerNotFoundException(account.customerId());
            }
            throw exception;
        }
    }

    @Override
    public Optional<Account> findById(UUID accountId) {
        return springDataRepository.findById(accountId).map(AccountMapper::toDomain);
    }

    @Override
    public Optional<Account> findByIdForUpdate(UUID accountId) {
        return springDataRepository.findByIdForUpdate(accountId).map(AccountMapper::toDomain);
    }

    @Override
    public AccountPage findAll(Optional<UUID> customerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, BY_NUMBER);
        Page<Account> result = customerId
                .map(id -> springDataRepository.findAllByCustomerId(id, pageable))
                .orElseGet(() -> springDataRepository.findAll(pageable))
                .map(AccountMapper::toDomain);
        return new AccountPage(page, size, result.getTotalElements(), result.getContent());
    }

    @Override
    public List<Account> findAllByCustomerForUpdate(UUID customerId) {
        return springDataRepository.findAllByCustomerIdForUpdate(customerId).stream()
                .map(AccountMapper::toDomain)
                .toList();
    }

    private static String constraintName(DataIntegrityViolationException exception) {
        return exception.getCause() instanceof ConstraintViolationException violation
                ? violation.getConstraintName()
                : null;
    }
}
