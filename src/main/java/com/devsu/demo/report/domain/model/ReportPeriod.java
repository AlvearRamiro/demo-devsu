package com.devsu.demo.report.domain.model;

import com.devsu.demo.report.domain.exception.InvalidReportPeriodException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public record ReportPeriod(LocalDate from, LocalDate to) {

    public ReportPeriod {
        if (from == null || to == null) {
            throw new InvalidReportPeriodException("The start and end dates are required");
        }
        if (from.isAfter(to)) {
            throw new InvalidReportPeriodException("The start date must not be after the end date");
        }
    }

    public Instant start() {
        return from.atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    public Instant end() {
        return to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
