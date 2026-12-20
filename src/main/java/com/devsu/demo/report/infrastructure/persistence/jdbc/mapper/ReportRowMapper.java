package com.devsu.demo.report.infrastructure.persistence.jdbc.mapper;

import com.devsu.demo.report.application.dto.AccountReport;
import com.devsu.demo.report.application.dto.CustomerAccounts;
import com.devsu.demo.report.application.dto.MovementReportItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class ReportRowMapper {

    private ReportRowMapper() {
    }

    public static Optional<CustomerAccounts> toCustomerAccounts(ResultSet rows) throws SQLException {
        if (!rows.next()) {
            return Optional.empty();
        }
        String customerName = rows.getString("customer_name");
        List<AccountReport> accounts = new ArrayList<>();
        do {
            if (rows.getObject("account_id") != null) {
                accounts.add(toAccount(rows));
            }
        } while (rows.next());
        return Optional.of(new CustomerAccounts(customerName, accounts));
    }

    private static AccountReport toAccount(ResultSet row) throws SQLException {
        return new AccountReport(
                row.getObject("account_id", UUID.class),
                row.getString("account_number"),
                row.getString("type"),
                row.getString("status"),
                row.getObject("created_at", OffsetDateTime.class).toInstant(),
                row.getBigDecimal("initial_balance"),
                row.getBigDecimal("balance"),
                List.of());
    }

    public static MovementReportItem toMovement(ResultSet row, int rowNumber) throws SQLException {
        return new MovementReportItem(
                row.getObject("account_id", UUID.class),
                row.getObject("movement_id", UUID.class),
                row.getObject("created_at", OffsetDateTime.class).toInstant(),
                row.getString("type"),
                row.getBigDecimal("amount"),
                row.getBigDecimal("balance"));
    }
}
