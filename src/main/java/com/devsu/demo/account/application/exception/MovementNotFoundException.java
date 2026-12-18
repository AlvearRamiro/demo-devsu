package com.devsu.demo.account.application.exception;

import java.util.UUID;

public class MovementNotFoundException extends RuntimeException {

    public MovementNotFoundException(UUID movementId) {
        super("Movement " + movementId + " not found");
    }
}
