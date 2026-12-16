package com.devsu.demo.customer.domain.model;

import com.devsu.demo.customer.domain.enums.CustomerStatus;
import java.util.UUID;

public record Customer(UUID id, Person person, String passwordHash, CustomerStatus status) {

    public Customer withPersonAndStatus(Person newPerson, CustomerStatus newStatus) {
        return new Customer(id, newPerson, passwordHash, newStatus);
    }

    public Customer withPasswordHash(String newPasswordHash) {
        return new Customer(id, person, newPasswordHash, status);
    }
}
