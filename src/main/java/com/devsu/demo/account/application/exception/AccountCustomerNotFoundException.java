package com.devsu.demo.account.application.exception;

import java.util.UUID;

public class AccountCustomerNotFoundException extends RuntimeException {

    public AccountCustomerNotFoundException(UUID customerId) {
        super("Customer " + customerId + " not found");
    }
}
