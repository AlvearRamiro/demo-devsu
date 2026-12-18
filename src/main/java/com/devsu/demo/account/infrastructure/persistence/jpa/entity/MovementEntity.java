package com.devsu.demo.account.infrastructure.persistence.jpa.entity;

import com.devsu.demo.account.domain.enums.MovementType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movement")
public class MovementEntity {

    @Id
    @Column(name = "movement_id")
    private UUID id;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "created_at")
    private Instant date;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(precision = 19, scale = 2)
    private BigDecimal balance;

    protected MovementEntity() {
        // Required by JPA
    }

    public MovementEntity(
            UUID id, UUID accountId, Instant date, MovementType type, BigDecimal amount, BigDecimal balance) {
        this.id = id;
        this.accountId = accountId;
        this.date = date;
        this.type = type;
        this.amount = amount;
        this.balance = balance;
    }

    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public Instant getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
