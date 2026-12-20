package com.devsu.demo.report.application.service;

import com.devsu.demo.report.application.cqrs.query.MovementReportQuery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.report.application.dto.AccountReport;
import com.devsu.demo.report.application.dto.CustomerAccounts;
import com.devsu.demo.report.application.dto.MovementReport;
import com.devsu.demo.report.application.dto.MovementReportItem;
import com.devsu.demo.report.application.exception.ReportCustomerNotFoundException;
import com.devsu.demo.report.application.port.out.MovementReportQueryPort;
import com.devsu.demo.report.application.usecase.ReportUseCases;
import com.devsu.demo.report.domain.exception.InvalidReportPeriodException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReportUseCasesServiceTest {

    private static final UUID ANA = UUID.randomUUID();
    private static final LocalDate JAN_1 = LocalDate.parse("2026-01-01");
    private static final LocalDate JAN_31 = LocalDate.parse("2026-01-31");
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant END = Instant.parse("2026-02-01T00:00:00Z");

    private static final AccountReport CHECKING = account("225487", "CHECKING", "650.00");
    private static final AccountReport SAVINGS = account("478758", "SAVINGS", "1435.00");
    private static final AccountReport UNUSED = account("585545", "SAVINGS", "2000.00");
    private static final MovementReportItem DEPOSIT = movement(CHECKING, "2026-01-01T00:00:00Z", "600.00", "700.00");
    private static final MovementReportItem PAYMENT = movement(CHECKING, "2026-01-20T00:00:00Z", "-50.00", "650.00");
    private static final MovementReportItem WITHDRAWAL = movement(SAVINGS, "2026-01-31T23:59:59Z", "-575.00", "1435.00");

    private final FakeReports reports = new FakeReports();
    private final ReportUseCases service = new ReportUseCasesService(reports);

    @Test
    void aSummaryListsTheAccountsWithoutReadingTheirMovements() {
        MovementReport report = service.movementReport(new MovementReportQuery(ANA, JAN_1, JAN_31, false));

        assertThat(report.customerId()).isEqualTo(ANA);
        assertThat(report.customerName()).isEqualTo("Ana Torres");
        assertThat(report.period().from()).isEqualTo(JAN_1);
        assertThat(report.period().to()).isEqualTo(JAN_31);
        assertThat(report.detailed()).isFalse();
        assertThat(report.accounts()).containsExactly(CHECKING, SAVINGS, UNUSED);
        assertThat(reports.askedAccounts).containsExactly(List.of(START, END));
        assertThat(reports.askedMovements).isEmpty();
    }

    @Test
    void aDetailedReportGivesEachAccountItsOwnMovementsInOrder() {
        MovementReport report = service.movementReport(new MovementReportQuery(ANA, JAN_1, JAN_31, true));

        assertThat(report.detailed()).isTrue();
        assertThat(report.accounts()).containsExactly(
                CHECKING.withMovements(List.of(DEPOSIT, PAYMENT)),
                SAVINGS.withMovements(List.of(WITHDRAWAL)),
                UNUSED);
        assertThat(reports.askedMovements).containsExactly(List.of(START, END));
    }

    @Test
    void rejectsACustomerThatDoesNotExist() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> service.movementReport(new MovementReportQuery(unknown, JAN_1, JAN_31, true)))
                .isInstanceOf(ReportCustomerNotFoundException.class)
                .hasMessage("Customer " + unknown + " not found");
        assertThat(reports.askedMovements).isEmpty();
    }

    @Test
    void checksThePeriodBeforeReadingAnything() {
        assertThatThrownBy(() -> service.movementReport(new MovementReportQuery(ANA, JAN_31, JAN_1, false)))
                .isInstanceOf(InvalidReportPeriodException.class);
        assertThat(reports.askedAccounts).isEmpty();
    }

    private static AccountReport account(String number, String type, String balance) {
        return new AccountReport(UUID.randomUUID(), number, type, "ACTIVE", Instant.parse("2026-01-01T09:00:00Z"),
                new BigDecimal("100.00"), new BigDecimal(balance), List.of());
    }

    private static MovementReportItem movement(AccountReport account, String date, String amount, String balance) {
        return new MovementReportItem(account.accountId(), UUID.randomUUID(), Instant.parse(date),
                amount.startsWith("-") ? "WITHDRAWAL" : "DEPOSIT", new BigDecimal(amount), new BigDecimal(balance));
    }

    private static class FakeReports implements MovementReportQueryPort {

        private final List<List<Instant>> askedAccounts = new ArrayList<>();
        private final List<List<Instant>> askedMovements = new ArrayList<>();

        @Override
        public Optional<CustomerAccounts> findAccounts(UUID customerId, Instant from, Instant to) {
            askedAccounts.add(List.of(from, to));
            return ANA.equals(customerId)
                    ? Optional.of(new CustomerAccounts("Ana Torres", List.of(CHECKING, SAVINGS, UNUSED)))
                    : Optional.empty();
        }

        @Override
        public List<MovementReportItem> findMovements(UUID customerId, Instant from, Instant to) {
            askedMovements.add(List.of(from, to));
            return List.of(DEPOSIT, PAYMENT, WITHDRAWAL);
        }
    }
}
