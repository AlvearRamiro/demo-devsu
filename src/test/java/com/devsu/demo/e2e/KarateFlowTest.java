package com.devsu.demo.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import io.karatelabs.core.Runner;
import io.karatelabs.core.SuiteResult;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Tag("karate")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class KarateFlowTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @LocalServerPort
    private int port;

    @Test
    void runsTheKarateFeatures() {
        SuiteResult result = Runner.path("classpath:karate")
                .systemProperty("baseUrl", "http://localhost:" + port)
                .systemProperty("today", LocalDate.now(ZoneOffset.UTC).toString())
                .outputDir("build/karate-reports")
                .parallel(1);

        assertThat(result.getScenarioCount()).isPositive();
        assertThat(result.getErrors()).isEmpty();
        assertThat(result.isFailed()).isFalse();
    }
}
