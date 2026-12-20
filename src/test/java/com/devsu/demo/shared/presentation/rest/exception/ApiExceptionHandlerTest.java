package com.devsu.demo.shared.presentation.rest.exception;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devsu.demo.account.application.exception.CustomerLookupFailedException;
import com.devsu.demo.account.application.usecase.AccountUseCases;
import com.devsu.demo.account.application.usecase.MovementUseCases;
import com.devsu.demo.customer.application.exception.CustomerNotFoundException;
import com.devsu.demo.customer.application.exception.DuplicateIdNumberException;
import com.devsu.demo.customer.application.usecase.CustomerUseCases;
import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import com.devsu.demo.report.application.usecase.ReportUseCases;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionTimedOutException;

@WebMvcTest
class ApiExceptionHandlerTest {

    private static final String VALID_CUSTOMER = """
            {"idNumber": "0912345678", "name": "Ana", "gender": "FEMALE", "age": 30,
             "address": "Main St 1", "phone": "+573119876543", "password": "password-1"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerUseCases customerUseCases;

    @MockitoBean
    private AccountUseCases accountUseCases;

    @MockitoBean
    private MovementUseCases movementUseCases;

    @MockitoBean
    private ReportUseCases reportUseCases;

    @Test
    void returnsNotFoundWhenTheCustomerDoesNotExist() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(customerUseCases.get(customerId)).thenThrow(new CustomerNotFoundException(customerId));

        mockMvc.perform(get("/api/v1/customers/{customerId}", customerId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Customer " + customerId + " not found"));
    }

    @Test
    void returnsConflictWhenTheIdNumberIsAlreadyRegistered() throws Exception {
        when(customerUseCases.create(any())).thenThrow(new DuplicateIdNumberException());

        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_CUSTOMER))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ID_NUMBER_ALREADY_REGISTERED"))
                .andExpect(jsonPath("$.detail").value("The ID number is already registered"));
    }

    @Test
    void returnsBadRequestWhenABusinessRuleFails() throws Exception {
        when(customerUseCases.create(any())).thenThrow(new InvalidCustomerException("Name is required"));

        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_CUSTOMER))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Name is required"));
    }

    @Test
    void returnsBadRequestWithTheInvalidFields() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors", hasItems("name must not be null", "password must not be null")));
    }

    @Test
    void returnsGatewayTimeoutWhenTheDatabaseTakesTooLong() throws Exception {
        for (RuntimeException timeout : List.of(
                new QueryTimeoutException("internal secret"),
                new TransactionTimedOutException("internal secret"),
                new CannotCreateTransactionException("internal secret"))) {
            reset(customerUseCases);
            when(customerUseCases.get(any())).thenThrow(timeout);

            mockMvc.perform(get("/api/v1/customers/{customerId}", UUID.randomUUID()))
                    .andExpect(status().isGatewayTimeout())
                    .andExpect(jsonPath("$.code").value("REQUEST_TIMEOUT"))
                    .andExpect(jsonPath("$.title").value("Request timed out"))
                    .andExpect(content().string(not(containsString("internal secret"))));
        }
    }

    @Test
    void hidesTheCauseOfUnexpectedErrors() throws Exception {
        when(customerUseCases.get(any())).thenThrow(new IllegalStateException("internal secret"));

        mockMvc.perform(get("/api/v1/customers/{customerId}", UUID.randomUUID()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.title").value("Unexpected error"))
                .andExpect(content().string(not(containsString("internal secret"))));
    }

    @Test
    void addsACodeToTheErrorsCreatedBySpring() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mockMvc.perform(patch("/api/v1/customers"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void answersAGetWithAnIdThatIsNotAUuidAsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/customers/not-a-uuid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Customer not-a-uuid not found"));
        mockMvc.perform(get("/api/v1/accounts/not-a-uuid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Account not-a-uuid not found"));
        mockMvc.perform(get("/api/v1/movements/not-a-uuid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MOVEMENT_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Movement not-a-uuid not found"));
        mockMvc.perform(put("/api/v1/accounts/not-a-uuid").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SAVINGS\", \"status\": \"ACTIVE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void returnsServiceUnavailableWhenCustomersCannotBeChecked() throws Exception {
        when(accountUseCases.create(any()))
                .thenThrow(new CustomerLookupFailedException("The customer service did not answer", null));

        mockMvc.perform(post("/api/v1/accounts").contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerId": "%s", "accountNumber": "478758", "type": "SAVINGS", "initialBalance": 10}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("CUSTOMER_SERVICE_UNAVAILABLE"))
                .andExpect(jsonPath("$.detail").value("Customers cannot be checked right now. Try again later."));
    }
}
