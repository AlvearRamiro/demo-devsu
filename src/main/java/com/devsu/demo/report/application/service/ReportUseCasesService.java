package com.devsu.demo.report.application.service;

import com.devsu.demo.report.application.cqrs.query.MovementReportQuery;
import com.devsu.demo.report.application.dto.AccountReport;
import com.devsu.demo.report.application.dto.CustomerAccounts;
import com.devsu.demo.report.application.dto.MovementReport;
import com.devsu.demo.report.application.dto.MovementReportItem;
import com.devsu.demo.report.application.exception.ReportCustomerNotFoundException;
import com.devsu.demo.report.application.port.out.MovementReportQueryPort;
import com.devsu.demo.report.application.usecase.ReportUseCases;
import com.devsu.demo.report.domain.model.ReportPeriod;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportUseCasesService implements ReportUseCases {

    private final MovementReportQueryPort reports;

    public ReportUseCasesService(MovementReportQueryPort reports) {
        this.reports = reports;
    }

    @Override
    public MovementReport movementReport(MovementReportQuery query) {
        ReportPeriod period = new ReportPeriod(query.from(), query.to());
        UUID customerId = query.customerId();
        CustomerAccounts customer = reports.findAccounts(customerId, period.start(), period.end())
                .orElseThrow(() -> new ReportCustomerNotFoundException(customerId));
        List<AccountReport> accounts = customer.accounts();
        if (query.detailed()) {
            Map<UUID, List<MovementReportItem>> movementsByAccount = reports
                    .findMovements(customerId, period.start(), period.end()).stream()
                    .collect(Collectors.groupingBy(MovementReportItem::accountId));
            accounts = accounts.stream()
                    .map(account -> account.withMovements(movementsByAccount.getOrDefault(account.accountId(), List.of())))
                    .toList();
        }
        return new MovementReport(customerId, customer.customerName(), period, query.detailed(), accounts);
    }
}
