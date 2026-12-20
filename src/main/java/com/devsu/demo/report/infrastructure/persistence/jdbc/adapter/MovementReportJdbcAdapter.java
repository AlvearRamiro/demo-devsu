package com.devsu.demo.report.infrastructure.persistence.jdbc.adapter;

import com.devsu.demo.report.application.dto.CustomerAccounts;
import com.devsu.demo.report.application.dto.MovementReportItem;
import com.devsu.demo.report.application.port.out.MovementReportQueryPort;
import com.devsu.demo.report.infrastructure.persistence.jdbc.mapper.ReportRowMapper;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class MovementReportJdbcAdapter implements MovementReportQueryPort {

    private static final String ACCOUNTS = """
            SELECT person.name AS customer_name,
                   account.account_id, account.account_number, account.type, account.status, account.created_at,
                   account.initial_balance,
                   COALESCE((SELECT movement.balance
                             FROM movement
                             WHERE movement.account_id = account.account_id AND movement.created_at < :to
                             ORDER BY movement.created_at DESC, movement.movement_id DESC
                             LIMIT 1),
                            account.initial_balance) AS balance
            FROM customer
            JOIN person ON person.id = customer.person_id
            LEFT JOIN account ON account.customer_id = customer.customer_id
                AND account.created_at >= :from AND account.created_at < :to
            WHERE customer.customer_id = :customerId
            ORDER BY account.account_number
            """;

    private static final String MOVEMENTS = """
            SELECT movement.account_id, movement.movement_id, movement.created_at, movement.type, movement.amount,
                   movement.balance
            FROM movement
            JOIN account ON account.account_id = movement.account_id
            WHERE account.customer_id = :customerId
              AND account.created_at >= :from AND account.created_at < :to
              AND movement.created_at >= :from AND movement.created_at < :to
            ORDER BY account.account_number, movement.created_at, movement.movement_id
            """;

    private final JdbcClient jdbc;

    MovementReportJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CustomerAccounts> findAccounts(UUID customerId, Instant from, Instant to) {
        return jdbc.sql(ACCOUNTS)
                .param("customerId", customerId)
                .param("from", from.atOffset(ZoneOffset.UTC))
                .param("to", to.atOffset(ZoneOffset.UTC))
                .query(ReportRowMapper::toCustomerAccounts);
    }

    @Override
    public List<MovementReportItem> findMovements(UUID customerId, Instant from, Instant to) {
        return jdbc.sql(MOVEMENTS)
                .param("customerId", customerId)
                .param("from", from.atOffset(ZoneOffset.UTC))
                .param("to", to.atOffset(ZoneOffset.UTC))
                .query(ReportRowMapper::toMovement)
                .list();
    }
}
