package com.devsu.demo.report.domain.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.report.domain.exception.InvalidReportPeriodException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReportPeriodTest {

    private static final LocalDate JAN_1 = LocalDate.parse("2026-01-01");
    private static final LocalDate JAN_31 = LocalDate.parse("2026-01-31");

    @Test
    void rejectsAPeriodThatEndsBeforeItStarts() {
        assertThatThrownBy(() -> new ReportPeriod(JAN_31, JAN_1))
                .isInstanceOf(InvalidReportPeriodException.class)
                .hasMessage("The start date must not be after the end date");
    }

    @Test
    void requiresBothDates() {
        assertThatThrownBy(() -> new ReportPeriod(null, JAN_31))
                .isInstanceOf(InvalidReportPeriodException.class)
                .hasMessage("The start and end dates are required");
        assertThatThrownBy(() -> new ReportPeriod(JAN_1, null))
                .isInstanceOf(InvalidReportPeriodException.class);
    }
}
