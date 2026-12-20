package com.devsu.demo.customer.application.port.out;

import java.util.UUID;

public interface CustomerEventPublisherPort {

    void customerDeactivated(UUID customerId);
}
