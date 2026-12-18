package com.devsu.demo.account.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.account.domain.enums.AccountStatus;
import com.devsu.demo.account.domain.enums.AccountType;
import com.devsu.demo.account.domain.exception.AccountInactiveException;
import com.devsu.demo.account.domain.exception.InsufficientBalanceException;
import com.devsu.demo.account.domain.exception.InvalidAccountException;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccountRulesTest {

    private static final UUID CUSTOMER_ID = UUID.randomUUID();

    @Test
    void keepsLeadingZerosInTheAccountNumber() {
        Account account = new Account(UUID.randomUUID(), "0478758", AccountType.SAVINGS, new BigDecimal("2000.00"),
                AccountStatus.ACTIVE, CUSTOMER_ID);

        assertThat(account.accountNumber()).isEqualTo("0478758");
    }

    @Test
    void rejectsAccountNumbersThatAreNotBetween6And20Digits() {
        for (String accountNumber : new String[] {null, "", "12345", "123456789012345678901", "47875A"}) {
            assertThatThrownBy(() -> new Account(UUID.randomUUID(), accountNumber, AccountType.SAVINGS, BigDecimal.TEN,
                    AccountStatus.ACTIVE, CUSTOMER_ID))
                    .as("account number %s", accountNumber)
                    .isInstanceOf(InvalidAccountException.class)
                    .hasMessage("Account number must have between 6 and 20 digits");
        }
    }

    @Test
    void aNewAccountStartsWithTheInitialBalance() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("2000.00"),
                AccountStatus.ACTIVE, CUSTOMER_ID);

        assertThat(account.balance()).isEqualTo(account.initialBalance());
    }

    @Test
    void acceptsAZeroBalanceAndTwoDecimals() {
        assertThat(new Account(UUID.randomUUID(), "478758", AccountType.CHECKING, BigDecimal.ZERO,
                AccountStatus.ACTIVE, CUSTOMER_ID).initialBalance()).isZero();
        assertThat(new Account(UUID.randomUUID(), "478758", AccountType.CHECKING, new BigDecimal("10.50"),
                AccountStatus.ACTIVE, CUSTOMER_ID).initialBalance()).isEqualByComparingTo("10.5");
        assertThat(new Account(UUID.randomUUID(), "478758", AccountType.CHECKING, new BigDecimal("10.500"),
                AccountStatus.ACTIVE, CUSTOMER_ID).initialBalance()).isEqualByComparingTo("10.5");
    }

    @Test
    void rejectsANegativeBalance() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("-0.01"),
                AccountStatus.ACTIVE, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Initial balance must not be negative");
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, null,
                AccountStatus.ACTIVE, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Initial balance must not be negative");
    }

    @Test
    void rejectsMoreThanTwoDecimals() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("10.001"),
                AccountStatus.ACTIVE, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Initial balance must have at most 2 decimals");
    }

    @Test
    void rejectsABalanceThatDoesNotFitInTheDatabase() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS,
                new BigDecimal("100000000000000000"), AccountStatus.ACTIVE, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Initial balance is too large");
    }

    @Test
    void requiresTypeStatusAndCustomer() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", null, BigDecimal.TEN,
                AccountStatus.ACTIVE, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Type is required");
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, BigDecimal.TEN,
                null, CUSTOMER_ID))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Status is required");
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, BigDecimal.TEN,
                AccountStatus.ACTIVE, null))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Customer is required");
    }

    @Test
    void aDepositRaisesTheBalanceAndKeepsTheInitialBalance() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("2000.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());

        Account afterDeposit = account.apply(new BigDecimal("600.00"));

        assertThat(afterDeposit.balance()).isEqualByComparingTo("2600");
        assertThat(afterDeposit.initialBalance()).isEqualByComparingTo("2000");
    }

    @Test
    void changingTypeAndStatusKeepsBothBalances() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("2000.00"),
                AccountStatus.ACTIVE, UUID.randomUUID()).apply(new BigDecimal("-575.00"));

        Account updated = account.withTypeAndStatus(AccountType.CHECKING, AccountStatus.INACTIVE);

        assertThat(updated.initialBalance()).isEqualByComparingTo("2000");
        assertThat(updated.balance()).isEqualByComparingTo("1425");
    }

    @Test
    void rejectsAWithdrawalLargerThanTheBalance() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("100.00"),
                AccountStatus.ACTIVE, UUID.randomUUID());

        assertThatThrownBy(() -> account.apply(new BigDecimal("-100.01")))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Insufficient balance");
    }

    @Test
    void rejectsAnyMovementOnAnInactiveAccount() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, new BigDecimal("100.00"),
                AccountStatus.INACTIVE, UUID.randomUUID());

        assertThatThrownBy(() -> account.apply(new BigDecimal("10.00")))
                .isInstanceOf(AccountInactiveException.class);
        assertThatThrownBy(() -> account.apply(new BigDecimal("-10.00")))
                .isInstanceOf(AccountInactiveException.class);
    }

    @Test
    void rejectsAMovementThatWouldMakeTheBalanceTooLarge() {
        Account account = new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS,
                new BigDecimal("99999999999999999.99"), AccountStatus.ACTIVE, UUID.randomUUID());

        assertThatThrownBy(() -> account.apply(new BigDecimal("10.00")))
                .isInstanceOf(InvalidMovementException.class)
                .hasMessage("The balance would be too large");
    }

    @Test
    void rejectsANegativeCurrentBalance() {
        assertThatThrownBy(() -> new Account(UUID.randomUUID(), "478758", AccountType.SAVINGS, BigDecimal.TEN,
                new BigDecimal("-1"), AccountStatus.ACTIVE, UUID.randomUUID()))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessage("Balance must not be negative");
    }
}
