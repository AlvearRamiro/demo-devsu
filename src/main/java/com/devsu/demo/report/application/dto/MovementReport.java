package com.devsu.demo.report.application.dto;

import com.devsu.demo.report.domain.model.ReportPeriod;
import java.util.List;
import java.util.UUID;

public record MovementReport(
        UUID customerId, String customerName, ReportPeriod period, boolean detailed, List<AccountReport> accounts) {
}
