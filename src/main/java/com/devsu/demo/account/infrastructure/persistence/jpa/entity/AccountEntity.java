package com.devsu.demo.account.infrastructure.persistence.jpa.entity;

import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "account")
public class AccountEntity {

    @Id
    @Column(name = "account_id")
    private UUID id;

    @Column(name = "account_number", updatable = false)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    private AccountType type;

    @Column(name = "initial_balance", precision = 19, scale = 2, updatable = false)
    private BigDecimal initialBalance;

    @Column(precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Column(name = "customer_id", updatable = false)
    private UUID customerId;

    protected AccountEntity() {
        // Required by JPA
    }

    public AccountEntity(
            UUID id, String accountNumber, AccountType type, BigDecimal initialBalance, BigDecimal balance,
            AccountStatus status, UUID customerId) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.initialBalance = initialBalance;
        this.balance = balance;
        this.status = status;
        this.customerId = customerId;
    }

    public UUID getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public UUID getCustomerId() {
        return customerId;
    }
}
