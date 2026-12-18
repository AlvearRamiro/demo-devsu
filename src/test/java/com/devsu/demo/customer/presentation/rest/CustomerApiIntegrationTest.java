package com.devsu.demo.customer.presentation.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Exercises the whole API against a real PostgreSQL. Requires Docker. */
@SpringBootTest(properties = "spring.transaction.default-timeout=2s")
@AutoConfigureMockMvc
@Testcontainers
class CustomerApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private static final String ANA_ID = "0912345678";
    private static final String LUIS_ID = "1712345678";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void emptyDatabase() {
        jdbc.execute("TRUNCATE movement, account, customer, person");
    }

    @Test
    void createsAndReadsACustomerWithoutExposingThePassword() throws Exception {
        String location = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Ana", ANA_ID))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.idNumber").value(ANA_ID))
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString("person"))));

        String stored = jdbc.queryForObject("SELECT password_hash FROM customer", String.class);
        assertThat(new BCryptPasswordEncoder().matches("password-1", stored)).isTrue();
    }

    @Test
    void rejectsAnIdNumberThatBelongsToSomeoneElse() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Ana", ANA_ID))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Luis", ANA_ID))))
                .andExpect(status().isConflict());

        assertThat(jdbc.queryForObject("SELECT count(*) FROM person", Integer.class)).isEqualTo(1);
    }

    @Test
    void updatesACustomerKeepingTheIdNumber() throws Exception {
        String location = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Ana", ANA_ID))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "status": "INACTIVE"}
                        """.formatted(details("Ana Maria", ANA_ID))))
                .andExpect(status().isOk());

        mockMvc.perform(get(location))
                .andExpect(jsonPath("$.status").value("INACTIVE"))
                .andExpect(jsonPath("$.name").value("Ana Maria"))
                .andExpect(jsonPath("$.idNumber").value(ANA_ID));
    }

    @Test
    void listsCustomersByNameInPages() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Luis", LUIS_ID))))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Ana", ANA_ID))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/customers?page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Ana"));
        mockMvc.perform(get("/api/v1/customers?page=-1&size=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.items.length()").value(2));
        mockMvc.perform(get("/api/v1/customers?size=1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }

    @Test
    void deletesTheCustomerAndItsPerson() throws Exception {
        String location = mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("Ana", ANA_ID))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(delete(location).accept(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        mockMvc.perform(get(location)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM person", Integer.class)).isZero();
    }

    @Test
    void reportsInvalidFields() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                        {%s, "password": "password-1"}
                        """.formatted(details("", ANA_ID))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasItem("name must not be blank")));
    }

    @Test
    void requiresAPasswordToCreateACustomer() throws Exception {
        for (String password : List.of("", ", \"password\": null", ", \"password\": \"\"", ", \"password\": \"short\"")) {
            mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                            {%s%s}
                            """.formatted(details("Ana", ANA_ID), password)))
                    .andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM customer", Integer.class)).isZero();
    }

    @Test
    void rejectsPhonesThatAreNotInInternationalFormat() throws Exception {
        for (String phone : List.of("3119876543", "+57 311 987 6543", "+57311abc6543", "+0573119876543")) {
            mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                            {%s, "password": "password-1"}
                            """.formatted(details("Ana", ANA_ID, phone))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors", hasItem("phone must look like +573119876543")));
        }
    }

    @Test
    void reportsATimeoutWhenTheDatabaseDoesNotAnswer() throws Exception {
        try (Connection blocker = dataSource.getConnection(); Statement statement = blocker.createStatement()) {
            blocker.setAutoCommit(false);
            statement.execute("LOCK TABLE customer, person IN ACCESS EXCLUSIVE MODE");

            mockMvc.perform(get("/api/v1/customers"))
                    .andExpect(status().isGatewayTimeout())
                    .andExpect(jsonPath("$.title").value("Request timed out"));
            mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                            {%s, "password": "password-1"}
                            """.formatted(details("Ana", ANA_ID))))
                    .andExpect(status().isGatewayTimeout());

            blocker.rollback();
        }
    }

    private static String details(String name, String idNumber) {
        return details(name, idNumber, "+573119876543");
    }

    private static String details(String name, String idNumber, String phone) {
        return """
                "idNumber": "%s", "name": "%s", "gender": "FEMALE", "age": 30, "address": "Main St 1", "phone": "%s"
                """.formatted(idNumber, name, phone);
    }
}
