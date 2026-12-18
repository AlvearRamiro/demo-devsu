package com.devsu.demo.account.domain.model;

import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import com.devsu.demo.account.domain.exception.AccountInactiveException;
import com.devsu.demo.account.domain.exception.InsufficientBalanceException;
import com.devsu.demo.account.domain.exception.InvalidAccountException;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

public record Account(
        UUID id,
        String accountNumber,
        AccountType type,
        BigDecimal initialBalance,
        BigDecimal balance,
        AccountStatus status,
        UUID customerId) {

    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("[0-9]{6,20}");

    public Account {
        if (accountNumber == null || !ACCOUNT_NUMBER.matcher(accountNumber).matches()) {
            throw new InvalidAccountException("Account number must have between 6 and 20 digits");
        }
        if (type == null) {
            throw new InvalidAccountException("Type is required");
        }
        if (initialBalance == null || initialBalance.signum() < 0) {
            throw new InvalidAccountException("Initial balance must not be negative");
        }
        if (!Money.hasAtMostTwoDecimals(initialBalance)) {
            throw new InvalidAccountException("Initial balance must have at most 2 decimals");
        }
        if (!Money.fits(initialBalance)) {
            throw new InvalidAccountException("Initial balance is too large");
        }
        if (balance == null || balance.signum() < 0) {
            throw new InvalidAccountException("Balance must not be negative");
        }
        if (status == null) {
            throw new InvalidAccountException("Status is required");
        }
        if (customerId == null) {
            throw new InvalidAccountException("Customer is required");
        }
        initialBalance = Money.normalize(initialBalance);
        balance = Money.normalize(balance);
    }

    public Account(
            UUID id, String accountNumber, AccountType type, BigDecimal initialBalance, AccountStatus status,
            UUID customerId) {
        this(id, accountNumber, type, initialBalance, initialBalance, status, customerId);
    }

    public Account withTypeAndStatus(AccountType newType, AccountStatus newStatus) {
        return new Account(id, accountNumber, newType, initialBalance, balance, newStatus, customerId);
    }

    public Account apply(BigDecimal amount) {
        if (status != AccountStatus.ACTIVE) {
            throw new AccountInactiveException();
        }
        BigDecimal newBalance = balance.add(amount);
        if (newBalance.signum() < 0) {
            throw new InsufficientBalanceException();
        }
        if (!Money.fits(newBalance)) {
            throw new InvalidMovementException("The balance would be too large");
        }
        return new Account(id, accountNumber, type, initialBalance, newBalance, status, customerId);
    }
}
