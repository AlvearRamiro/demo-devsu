package com.devsu.demo.account.presentation.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.Map;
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

/** Exercises the account API, and how it works with customers, against a real PostgreSQL. Requires Docker. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class AccountApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private String customerId;

    @BeforeEach
    void startWithOneCustomer() throws Exception {
        jdbc.execute("TRUNCATE movement, account, customer, person");
        String body = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {"idNumber": "0912345678", "name": "Ana", "gender": "FEMALE", "age": 30,
                         "address": "Main St 1", "phone": "+573119876543", "password": "password-1"}
                        """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        customerId = JsonPath.read(body, "$.customerId");
    }

    @Test
    void opensAndReadsAnActiveAccount() throws Exception {
        String location = mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 2000.00}
                        """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.accountNumber").value("478758"))
                .andExpect(jsonPath("$.type").value("SAVINGS"))
                .andExpect(jsonPath("$.initialBalance").value(2000.0))
                .andExpect(jsonPath("$.balance").value(2000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        UUID accountId = UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM account WHERE account_id = ?", accountId);
        assertThat(row)
                .containsEntry("customer_id", UUID.fromString(customerId))
                .containsEntry("account_number", "478758")
                .containsEntry("type", "SAVINGS")
                .containsEntry("initial_balance", new BigDecimal("2000.00"))
                .containsEntry("balance", new BigDecimal("2000.00"))
                .containsEntry("status", "ACTIVE");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM account", Integer.class)).isEqualTo(1);
    }

    @Test
    void rejectsAnAccountForACustomerThatDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM account", Integer.class)).isZero();
    }

    @Test
    void rejectsAnAccountNumberThatIsAlreadyRegistered() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "CHECKING", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NUMBER_ALREADY_REGISTERED"));
    }

    @Test
    void rejectsInvalidBalances() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": -1}
                        """.formatted(customerId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasItem("initialBalance must be greater than or equal to 0")));

        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10.001}
                        """.formatted(customerId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Initial balance must have at most 2 decimals"));
    }

    @Test
    void changesTheTypeAndStatus() throws Exception {
        String location = mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "CHECKING", "status": "INACTIVE"}
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(get(location))
                .andExpect(jsonPath("$.status").value("INACTIVE"))
                .andExpect(jsonPath("$.accountNumber").value("478758"));

        UUID accountId = UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
        Map<String, Object> row = jdbc.queryForMap("SELECT * FROM account WHERE account_id = ?", accountId);
        assertThat(row)
                .containsEntry("type", "CHECKING")
                .containsEntry("status", "INACTIVE")
                .containsEntry("account_number", "478758")
                .containsEntry("customer_id", UUID.fromString(customerId))
                .containsEntry("initial_balance", new BigDecimal("10.00"))
                .containsEntry("balance", new BigDecimal("10.00"));
    }

    @Test
    void listsTheAccountsOfACustomerByNumber() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "585545", "type": "CHECKING", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/accounts?customerId={customerId}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.items[0].accountNumber").value("478758"))
                .andExpect(jsonPath("$.items[1].accountNumber").value("585545"));
        mockMvc.perform(get("/api/v1/accounts?customerId={customerId}", UUID.randomUUID()))
                .andExpect(jsonPath("$.totalItems").value(0));
        mockMvc.perform(get("/api/v1/accounts?customerId=not-a-uuid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.items.length()").value(0));
        mockMvc.perform(get("/api/v1/accounts?page=-1&size=1000"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void doesNotDeleteACustomerThatHasAccounts() throws Exception {
        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/customers/{customerId}", customerId).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CUSTOMER_HAS_ACCOUNTS"));
        mockMvc.perform(get("/api/v1/customers/{customerId}", customerId)).andExpect(status().isOk());
    }

    @Test
    void hasNoRouteToDeleteAnAccount() throws Exception {
        String location = mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(delete(location).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(get(location)).andExpect(status().isOk());
    }
}
