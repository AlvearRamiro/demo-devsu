package com.devsu.demo.customer.application.command;

import com.devsu.demo.customer.domain.enums.CustomerStatus;
import com.devsu.demo.customer.domain.valueobject.RawPassword;
import java.util.Optional;
import java.util.UUID;

public record UpdateCustomerCommand(
        UUID customerId,
        PersonCommandData person,
        Optional<RawPassword> newPassword,
        CustomerStatus status) {
}
