package com.devsu.demo.report.application.usecase;

import com.devsu.demo.report.application.cqrs.query.MovementReportQuery;
import com.devsu.demo.report.application.dto.MovementReport;

public interface ReportUseCases {

    MovementReport movementReport(MovementReportQuery query);
}
