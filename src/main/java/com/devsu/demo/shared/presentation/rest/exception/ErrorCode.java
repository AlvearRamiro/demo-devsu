package com.devsu.demo.shared.presentation.rest.exception;

import org.springframework.http.HttpStatus;

/** The stable codes the API returns in the {@code code} of an error, with the status of each one. */
enum ErrorCode {

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND),
    ID_NUMBER_ALREADY_REGISTERED(HttpStatus.CONFLICT),
    CUSTOMER_HAS_ACCOUNTS(HttpStatus.CONFLICT),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND),
    ACCOUNT_NUMBER_ALREADY_REGISTERED(HttpStatus.CONFLICT),
    ACCOUNT_INACTIVE(HttpStatus.CONFLICT),
    INSUFFICIENT_BALANCE(HttpStatus.CONFLICT),
    MOVEMENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    CUSTOMER_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    REQUEST_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    HttpStatus status() {
        return status;
    }
}
