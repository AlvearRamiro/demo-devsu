package com.devsu.demo.report.presentation.rest.controller;

import com.devsu.demo.report.application.cqrs.query.MovementReportQuery;
import com.devsu.demo.report.application.usecase.ReportUseCases;
import com.devsu.demo.report.presentation.rest.generated.ReportsApi;
import com.devsu.demo.report.presentation.rest.generated.model.MovementReportResponse;
import com.devsu.demo.report.presentation.rest.mapper.ReportRestMapper;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReportController implements ReportsApi {

    private final ReportUseCases reportUseCases;

    ReportController(ReportUseCases reportUseCases) {
        this.reportUseCases = reportUseCases;
    }

    @Override
    public ResponseEntity<MovementReportResponse> getMovementReport(
            UUID customerId, LocalDate from, LocalDate to, Boolean detailed) {
        return ResponseEntity.ok(ReportRestMapper.toResponse(
                reportUseCases.movementReport(new MovementReportQuery(customerId, from, to, Boolean.TRUE.equals(detailed)))));
    }
}
