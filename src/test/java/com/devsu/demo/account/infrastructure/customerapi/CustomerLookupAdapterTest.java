package com.devsu.demo.account.infrastructure.customerapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.times;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.devsu.demo.account.application.exception.CustomerLookupFailedException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class CustomerLookupAdapterTest {

    private static final String BASE_URL = "http://customers";
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final String CUSTOMER_URL = BASE_URL + "/api/v1/customers/" + CUSTOMER_ID;

    private MockRestServiceServer server;
    private CircuitBreaker circuitBreaker;
    private CustomerLookupAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        // Same settings as resilience4j.circuitbreaker.instances.customer in application.yml; keep them in sync
        circuitBreaker = CircuitBreaker.of("customer", CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .permittedNumberOfCallsInHalfOpenState(3)
                .build());
        adapter = new CustomerLookupAdapter(() -> BASE_URL, builder.build(), circuitBreaker);
    }

    @Test
    void findsACustomer() {
        server.expect(requestTo(CUSTOMER_URL)).andRespond(withSuccess());

        assertThat(adapter.exists(CUSTOMER_ID)).isTrue();
    }

    @Test
    void doesNotOpenWhenCustomersDoNotExist() {
        server.expect(times(5), requestTo(CUSTOMER_URL)).andRespond(withResourceNotFound());

        for (int i = 0; i < 5; i++) {
            assertThat(adapter.exists(CUSTOMER_ID)).isFalse();
        }
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        server.verify();
    }

    @Test
    void stopsCallingTheCustomerServiceWhileItFails() {
        server.expect(times(5), requestTo(CUSTOMER_URL)).andRespond(withServerError());

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> adapter.exists(CUSTOMER_ID))
                    .isInstanceOf(CustomerLookupFailedException.class)
                    .hasMessage("The customer service answered 500");
        }

        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThatThrownBy(() -> adapter.exists(CUSTOMER_ID))
                .isInstanceOf(CustomerLookupFailedException.class)
                .hasCauseInstanceOf(CallNotPermittedException.class);
        server.verify();
    }

    @Test
    void reportsACustomerServiceThatDoesNotAnswer() {
        server.expect(requestTo(CUSTOMER_URL)).andRespond(request -> {
            throw new java.net.SocketTimeoutException("read timed out");
        });

        assertThatThrownBy(() -> adapter.exists(CUSTOMER_ID))
                .isInstanceOf(CustomerLookupFailedException.class)
                .hasMessage("The customer service did not answer");
    }
}
