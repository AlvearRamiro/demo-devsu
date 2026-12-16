package com.devsu.demo.customer.domain.valueobject;

import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import java.nio.charset.StandardCharsets;

public record RawPassword(String value) {

    private static final int MIN_CHARACTERS = 8;
    private static final int MAX_BYTES = 72; // BCrypt cannot hash more than this

    public RawPassword {
        if (value == null || value.isBlank() || value.length() < MIN_CHARACTERS) {
            throw new InvalidCustomerException("Password must have at least " + MIN_CHARACTERS + " characters");
        }
        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new InvalidCustomerException("Password must not exceed " + MAX_BYTES + " bytes");
        }
    }

    @Override
    public String toString() {
        return "*******";
    }
}
