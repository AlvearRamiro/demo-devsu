package com.devsu.demo.account.application.exception;

public class CustomerLookupFailedException extends RuntimeException {

    public CustomerLookupFailedException(String message) {
        super(message);
    }

    public CustomerLookupFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
