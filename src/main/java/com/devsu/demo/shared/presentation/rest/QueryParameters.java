package com.devsu.demo.shared.presentation.rest;

import java.util.Optional;
import java.util.UUID;

/** Reads optional query parameters without rejecting the request: a value that cannot be read counts as missing. */
public final class QueryParameters {

    private QueryParameters() {
    }

    public static Optional<UUID> uuid(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException notAUuid) {
            return Optional.empty();
        }
    }
}
