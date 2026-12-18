package com.devsu.demo.customer.application.exception;

public class CustomerHasAccountsException extends RuntimeException {

    public CustomerHasAccountsException() {
        super("The customer has accounts, so it cannot be deleted");
    }
}
