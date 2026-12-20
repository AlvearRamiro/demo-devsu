package com.devsu.demo.report.presentation.rest.mapper;

import com.devsu.demo.report.application.dto.AccountReport;
import com.devsu.demo.report.application.dto.MovementReport;
import com.devsu.demo.report.application.dto.MovementReportItem;
import com.devsu.demo.report.presentation.rest.generated.model.AccountStatus;
import com.devsu.demo.report.presentation.rest.generated.model.AccountType;
import com.devsu.demo.report.presentation.rest.generated.model.MovementReportResponse;
import com.devsu.demo.report.presentation.rest.generated.model.MovementType;
import java.time.ZoneOffset;

public final class ReportRestMapper {

    private ReportRestMapper() {
    }

    public static MovementReportResponse toResponse(MovementReport report) {
        return new MovementReportResponse()
                .customerId(report.customerId())
                .customerName(report.customerName())
                .from(report.period().from())
                .to(report.period().to())
                .detailed(report.detailed())
                .accounts(report.accounts().stream().map(account -> toResponse(account, report.detailed())).toList());
    }

    private static com.devsu.demo.report.presentation.rest.generated.model.AccountReport toResponse(
            AccountReport account, boolean detailed) {
        return new com.devsu.demo.report.presentation.rest.generated.model.AccountReport()
                .accountId(account.accountId())
                .accountNumber(account.accountNumber())
                .accountType(AccountType.fromValue(account.accountType()))
                .accountStatus(AccountStatus.fromValue(account.accountStatus()))
                .createdAt(account.createdAt().atOffset(ZoneOffset.UTC))
                .initialBalance(account.initialBalance())
                .balance(account.balance())
                .movements(detailed ? account.movements().stream().map(ReportRestMapper::toResponse).toList() : null);
    }

    private static com.devsu.demo.report.presentation.rest.generated.model.MovementReportItem toResponse(
            MovementReportItem movement) {
        return new com.devsu.demo.report.presentation.rest.generated.model.MovementReportItem()
                .movementId(movement.movementId())
                .date(movement.date().atOffset(ZoneOffset.UTC))
                .type(MovementType.fromValue(movement.type()))
                .amount(movement.amount())
                .balance(movement.balance());
    }
}
