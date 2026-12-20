package com.devsu.demo.report.application.cqrs.query;

import java.time.LocalDate;
import java.util.UUID;

public record MovementReportQuery(UUID customerId, LocalDate from, LocalDate to, boolean detailed) {
}
