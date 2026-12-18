package com.devsu.demo.account.domain.exception;

public class AccountInactiveException extends RuntimeException {

    public AccountInactiveException() {
        super("The account is inactive and accepts no movements");
    }
}
