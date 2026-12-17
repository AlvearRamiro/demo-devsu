package com.devsu.demo.customer.infrastructure.persistence.jpa.entity;

import com.devsu.demo.customer.domain.enums.CustomerStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "customer")
public class CustomerEntity {

    @Id
    @Column(name = "customer_id")
    private UUID id;

    @OneToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "person_id")
    private PersonEntity person;

    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;

    protected CustomerEntity() {
        // Required by JPA
    }

    public CustomerEntity(
            UUID id, PersonEntity person, String passwordHash, CustomerStatus status) {
        this.id = id;
        this.person = person;
        this.passwordHash = passwordHash;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public PersonEntity getPerson() {
        return person;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public CustomerStatus getStatus() {
        return status;
    }
}
