package com.devsu.demo.account.application.exception;

public class DuplicateAccountNumberException extends RuntimeException {

    public DuplicateAccountNumberException() {
        super("The account number is already registered");
    }
}
