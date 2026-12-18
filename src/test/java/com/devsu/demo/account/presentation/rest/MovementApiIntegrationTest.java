package com.devsu.demo.account.presentation.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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

/** Exercises movements against a real PostgreSQL. Requires Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class MovementApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private String customerId;
    private String accountId;

    @BeforeEach
    void startWithOneAccountOf2000() throws Exception {
        jdbc.execute("TRUNCATE movement, account, customer, person");
        String customer = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"idNumber": "0912345678", "name": "Ana", "gender": "FEMALE", "age": 30,
                         "address": "Main St 1", "phone": "+573119876543", "password": "password-1"}
                        """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        customerId = JsonPath.read(customer, "$.customerId");
        String account = mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 2000}
                        """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        accountId = JsonPath.read(account, "$.accountId");
    }

    @Test
    void depositsAndWithdrawalsChangeTheBalance() throws Exception {
        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": 600}
                        """.formatted(accountId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.balance").value(2600.0));

        String location = mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": -575}
                        """.formatted(accountId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(-575.0))
                .andExpect(jsonPath("$.balance").value(2025.0))
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.balance").value(2025.0));
        mockMvc.perform(get("/api/v1/accounts/{accountId}", accountId))
                .andExpect(jsonPath("$.initialBalance").value(2000.0))
                .andExpect(jsonPath("$.balance").value(2025.0));

        Map<String, Object> account = jdbc.queryForMap(
                "SELECT initial_balance, balance FROM account WHERE account_id = ?", UUID.fromString(accountId));
        assertThat(account)
                .containsEntry("initial_balance", new BigDecimal("2000.00"))
                .containsEntry("balance", new BigDecimal("2025.00"));

        List<Map<String, Object>> movements = jdbc.queryForList(
                "SELECT type, amount, balance FROM movement WHERE account_id = ? ORDER BY created_at",
                UUID.fromString(accountId));
        assertThat(movements).containsExactly(
                Map.of("type", "DEPOSIT", "amount", new BigDecimal("600.00"), "balance", new BigDecimal("2600.00")),
                Map.of("type", "WITHDRAWAL", "amount", new BigDecimal("-575.00"), "balance", new BigDecimal("2025.00")));
    }

    @Test
    void rejectsAWithdrawalLargerThanTheBalance() throws Exception {
        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": -2000.01}
                        """.formatted(accountId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_BALANCE"))
                .andExpect(jsonPath("$.detail").value("Insufficient balance"));

        mockMvc.perform(get("/api/v1/accounts/{accountId}", accountId)).andExpect(jsonPath("$.balance").value(2000.0));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM movement", Integer.class)).isZero();
    }

    @Test
    void rejectsMovementsOnAnInactiveAccount() throws Exception {
        mockMvc.perform(put("/api/v1/accounts/{accountId}", accountId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SAVINGS\", \"status\": \"INACTIVE\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": 100}
                        """.formatted(accountId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_INACTIVE"));
    }

    @Test
    void rejectsInvalidMovements() throws Exception {
        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": 100}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s", "amount": 0}
                        """.formatted(accountId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Amount must not be 0"));
        mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountId": "%s"}
                        """.formatted(accountId)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/movements/{movementId}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MOVEMENT_NOT_FOUND"));
    }

    @Test
    void listsTheMovementsOfAnAccountNewestFirst() throws Exception {
        for (int amount : new int[] {100, -50, 25}) {
            mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON).content("""
                            {"accountId": "%s", "amount": %d}
                            """.formatted(accountId, amount)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/movements?accountId={accountId}", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.items[0].amount").value(25.0))
                .andExpect(jsonPath("$.items[0].balance").value(2075.0))
                .andExpect(jsonPath("$.items[2].amount").value(100.0));
        mockMvc.perform(get("/api/v1/movements?accountId=not-a-uuid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void withdrawalsAtTheSameTimeNeverOverdrawTheAccount() throws Exception {
        List<Callable<Integer>> withdrawals = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            withdrawals.add(() -> mockMvc.perform(post("/api/v1/movements").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"accountId\": \"%s\", \"amount\": -400}".formatted(accountId)))
                    .andReturn().getResponse().getStatus());
        }

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            for (Future<Integer> result : executor.invokeAll(withdrawals)) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).filteredOn(status -> status == 201).hasSize(5);
        assertThat(statuses).filteredOn(status -> status == 409).hasSize(5);
        assertThat(jdbc.queryForObject("SELECT balance FROM account", BigDecimal.class)).isZero();
    }
}
