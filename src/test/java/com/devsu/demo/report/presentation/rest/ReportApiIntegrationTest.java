package com.devsu.demo.report.presentation.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Exercises the movement report against a real PostgreSQL. Requires Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class ReportApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private static final String JANUARY = "/api/v1/reports?customerId={customerId}&from=2026-01-01&to=2026-01-31";

    private String customerId;

    @BeforeEach
    void startWithOneCustomer() throws Exception {
        jdbc.execute("TRUNCATE movement, account, customer, person");
        customerId = createCustomer("0912345678", "Ana Torres");
    }

    @Test
    void aSummaryListsTheAccountsOpenedInThePeriodWithTheirBalanceAtItsEnd() throws Exception {
        givenAnaOpenedAccountsAroundJanuary();

        mockMvc.perform(get(JANUARY, customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerName").value("Ana Torres"))
                .andExpect(jsonPath("$.from").value("2026-01-01"))
                .andExpect(jsonPath("$.to").value("2026-01-31"))
                .andExpect(jsonPath("$.detailed").value(false))
                .andExpect(jsonPath("$.accounts", hasSize(2)))
                .andExpect(jsonPath("$.accounts[0].accountNumber").value("225487"))
                .andExpect(jsonPath("$.accounts[0].accountType").value("CHECKING"))
                .andExpect(jsonPath("$.accounts[0].accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.accounts[0].createdAt").value("2026-01-01T00:00:00Z"))
                .andExpect(jsonPath("$.accounts[0].initialBalance").value(100.0))
                .andExpect(jsonPath("$.accounts[0].balance").value(650.0))
                .andExpect(jsonPath("$.accounts[0].movements").doesNotExist())
                .andExpect(jsonPath("$.accounts[1].accountNumber").value("478758"))
                .andExpect(jsonPath("$.accounts[1].createdAt").value("2026-01-31T12:00:00Z"))
                .andExpect(jsonPath("$.accounts[1].initialBalance").value(2000.0))
                // 1435 today, but the deposit of February 1 is after the period
                .andExpect(jsonPath("$.accounts[1].balance").value(1425.0))
                .andExpect(jsonPath("$.accounts[1].movements").doesNotExist());
    }

    @Test
    void aDetailedReportListsTheMovementsOfEachAccountOpenedInThePeriod() throws Exception {
        givenAnaOpenedAccountsAroundJanuary();

        // 585545 had a movement in January too, but it was opened in December
        mockMvc.perform(get(JANUARY + "&detailed=true", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detailed").value(true))
                .andExpect(jsonPath("$.accounts", hasSize(2)))
                .andExpect(jsonPath("$.accounts[0].accountNumber").value("225487"))
                .andExpect(jsonPath("$.accounts[0].movements", hasSize(2)))
                .andExpect(jsonPath("$.accounts[0].movements[0].date").value("2026-01-01T00:00:00Z"))
                .andExpect(jsonPath("$.accounts[0].movements[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$.accounts[0].movements[0].amount").value(600.0))
                .andExpect(jsonPath("$.accounts[0].movements[0].balance").value(700.0))
                .andExpect(jsonPath("$.accounts[0].movements[1].date").value("2026-01-20T08:30:00Z"))
                .andExpect(jsonPath("$.accounts[0].movements[1].amount").value(-50.0))
                .andExpect(jsonPath("$.accounts[1].accountNumber").value("478758"))
                .andExpect(jsonPath("$.accounts[1].movements", hasSize(1)))
                .andExpect(jsonPath("$.accounts[1].movements[0].date").value("2026-01-31T23:59:59Z"))
                .andExpect(jsonPath("$.accounts[1].movements[0].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.accounts[1].movements[0].amount").value(-575.0))
                .andExpect(jsonPath("$.accounts[1].movements[0].balance").value(1425.0));
    }

    @Test
    void aCustomerWithoutAccountsGetsNoAccounts() throws Exception {
        // Must not be mistaken for a customer that does not exist
        mockMvc.perform(get(JANUARY + "&detailed=true", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Ana Torres"))
                .andExpect(jsonPath("$.accounts", hasSize(0)));
    }

    @Test
    void rejectsAnInvalidRequest() throws Exception {
        mockMvc.perform(get("/api/v1/reports?customerId={customerId}&from=2026-01-01&to=2026-01-31", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));
        mockMvc.perform(get("/api/v1/reports?customerId={customerId}&from=2026-02-01&to=2026-01-31", customerId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("The start date must not be after the end date"));
        mockMvc.perform(get("/api/v1/reports?customerId={customerId}&from=2026-01-01", customerId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mockMvc.perform(get("/api/v1/reports?customerId={customerId}&from=01/01/2026&to=2026-01-31", customerId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mockMvc.perform(get("/api/v1/reports?customerId=not-a-uuid&from=2026-01-01&to=2026-01-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    private void givenAnaOpenedAccountsAroundJanuary() throws Exception {
        String december = openedAt(createAccount(customerId, "585545", "SAVINGS", 300), "2025-12-31T23:59:59Z");
        String checking = openedAt(createAccount(customerId, "225487", "CHECKING", 100), "2026-01-01T00:00:00Z");
        String savings = openedAt(createAccount(customerId, "478758", "SAVINGS", 2000), "2026-01-31T12:00:00Z");
        openedAt(createAccount(customerId, "696969", "CHECKING", 50), "2026-02-01T00:00:00Z");
        String ofLuis = openedAt(
                createAccount(createCustomer("0987654321", "Luis Paz"), "495878", "SAVINGS", 500), "2026-01-15T00:00:00Z");
        movementAt(december, 10, "2026-01-10T00:00:00Z");   // 310
        movementAt(checking, 600, "2026-01-01T00:00:00Z");  // 700, first instant of the period
        movementAt(checking, -50, "2026-01-20T08:30:00Z");  // 650
        movementAt(savings, -575, "2026-01-31T23:59:59Z");  // 1425, last instant of the period
        movementAt(savings, 10, "2026-02-01T00:00:00Z");    // 1435, after the period
        movementAt(ofLuis, 10, "2026-01-15T12:00:00Z");
    }

    private String openedAt(String accountId, String date) {
        jdbc.update("UPDATE account SET created_at = ? WHERE account_id = ?",
                Timestamp.from(Instant.parse(date)), UUID.fromString(accountId));
        return accountId;
    }

    private String createCustomer(String idNumber, String name) throws Exception {
        String body = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"idNumber": "%s", "name": "%s", "gender": "FEMALE", "age": 30,
                         "address": "Main St 1", "phone": "+573119876543", "password": "password-1"}
                        """.formatted(idNumber, name)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.customerId");
    }

    private String createAccount(String owner, String number, String type, int initialBalance) throws Exception {
        String body = mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "%s", "type": "%s", "initialBalance": %d}
                        """.formatted(owner, number, type, initialBalance)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accountId");
    }

    private void movementAt(String accountId, int amount, String date) throws Exception {
        String body = mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": %d}
                        """.formatted(accountId, amount)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String movementId = JsonPath.read(body, "$.movementId");
        jdbc.update("UPDATE movement SET created_at = ? WHERE movement_id = ?",
                Timestamp.from(Instant.parse(date)), UUID.fromString(movementId));
    }
}
