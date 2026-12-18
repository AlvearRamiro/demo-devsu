package com.devsu.demo.account.domain.model;

import com.devsu.demo.account.domain.enums.MovementType;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Movement(UUID id, UUID accountId, Instant date, BigDecimal amount, BigDecimal balance) {

    public Movement {
        if (accountId == null) {
            throw new InvalidMovementException("Account is required");
        }
        if (date == null) {
            throw new InvalidMovementException("Date is required");
        }
        checkAmount(amount);
        if (balance == null || balance.signum() < 0) {
            throw new InvalidMovementException("Balance must not be negative");
        }
        amount = Money.normalize(amount);
        balance = Money.normalize(balance);
    }

    public static void checkAmount(BigDecimal amount) {
        if (amount == null || amount.signum() == 0) {
            throw new InvalidMovementException("Amount must not be 0");
        }
        if (!Money.hasAtMostTwoDecimals(amount)) {
            throw new InvalidMovementException("Amount must have at most 2 decimals");
        }
        if (!Money.fits(amount)) {
            throw new InvalidMovementException("Amount is too large");
        }
    }

    public MovementType type() {
        return amount.signum() > 0 ? MovementType.DEPOSIT : MovementType.WITHDRAWAL;
    }
}
