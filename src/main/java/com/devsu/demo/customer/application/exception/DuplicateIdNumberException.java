package com.devsu.demo.customer.application.exception;

public class DuplicateIdNumberException extends RuntimeException {

    public DuplicateIdNumberException() {
        super("The ID number is already registered");
    }
}
