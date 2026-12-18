package com.devsu.demo.account.application.port.out;

import java.util.UUID;

public interface CustomerLookupPort {

    /**
     * Whether the customer exists.
     *
     * @throws com.devsu.demo.account.application.exception.CustomerLookupFailedException when it cannot be known
     */
    boolean exists(UUID customerId);
}
