package com.devsu.demo.account.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.account.domain.enums.MovementType;
import com.devsu.demo.account.domain.exception.InvalidMovementException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MovementRulesTest {

    @Test
    void theSignOfTheAmountGivesTheType() {
        Movement deposit = new Movement(UUID.randomUUID(), UUID.randomUUID(), Instant.now(),
                new BigDecimal("600"), new BigDecimal("600"));
        Movement withdrawal = new Movement(UUID.randomUUID(), UUID.randomUUID(), Instant.now(),
                new BigDecimal("-575"), BigDecimal.ZERO);

        assertThat(deposit.type()).isEqualTo(MovementType.DEPOSIT);
        assertThat(withdrawal.type()).isEqualTo(MovementType.WITHDRAWAL);
    }

    @Test
    void rejectsAmountsThatCannotBeAMovement() {
        assertThatThrownBy(() -> Movement.checkAmount(null)).hasMessage("Amount must not be 0");
        assertThatThrownBy(() -> Movement.checkAmount(new BigDecimal("0.00"))).hasMessage("Amount must not be 0");
        assertThatThrownBy(() -> Movement.checkAmount(new BigDecimal("-10.001")))
                .isInstanceOf(InvalidMovementException.class)
                .hasMessage("Amount must have at most 2 decimals");
        assertThatThrownBy(() -> Movement.checkAmount(new BigDecimal("-100000000000000000")))
                .isInstanceOf(InvalidMovementException.class)
                .hasMessage("Amount is too large");
    }

    @Test
    void requiresAccountDateAndAValidBalance() {
        assertThatThrownBy(() -> new Movement(UUID.randomUUID(), null, Instant.now(), BigDecimal.ONE, BigDecimal.ONE))
                .hasMessage("Account is required");
        assertThatThrownBy(() -> new Movement(UUID.randomUUID(), UUID.randomUUID(), null, BigDecimal.ONE, BigDecimal.ONE))
                .hasMessage("Date is required");
        assertThatThrownBy(() -> new Movement(UUID.randomUUID(), UUID.randomUUID(), Instant.now(), BigDecimal.ONE,
                new BigDecimal("-1")))
                .hasMessage("Balance must not be negative");
    }
}
