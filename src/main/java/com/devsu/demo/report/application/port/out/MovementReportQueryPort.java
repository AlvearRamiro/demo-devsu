package com.devsu.demo.report.application.port.out;

import com.devsu.demo.report.application.dto.CustomerAccounts;
import com.devsu.demo.report.application.dto.MovementReportItem;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovementReportQueryPort {

    Optional<CustomerAccounts> findAccounts(UUID customerId, Instant from, Instant to);

    List<MovementReportItem> findMovements(UUID customerId, Instant from, Instant to);
}
