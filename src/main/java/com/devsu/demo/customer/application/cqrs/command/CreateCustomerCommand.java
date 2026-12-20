package com.devsu.demo.customer.application.cqrs.command;

import com.devsu.demo.customer.domain.valueobject.RawPassword;

public record CreateCustomerCommand(PersonCommandData person, RawPassword password) {
}
