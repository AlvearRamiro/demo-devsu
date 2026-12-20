package com.devsu.demo.report.application.exception;

import java.util.UUID;

public class ReportCustomerNotFoundException extends RuntimeException {

    public ReportCustomerNotFoundException(UUID customerId) {
        super("Customer " + customerId + " not found");
    }
}
