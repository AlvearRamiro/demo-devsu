package com.devsu.demo.account.infrastructure.customerapi;

import com.devsu.demo.account.application.exception.CustomerLookupFailedException;
import com.devsu.demo.account.application.port.out.CustomerLookupPort;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
class CustomerLookupAdapter implements CustomerLookupPort {

    static final String CIRCUIT_BREAKER = "customer";

    private static final String CUSTOMER_PATH = "/api/v1/customers/{customerId}";

    private final Supplier<String> baseUrl;
    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    @Autowired
    CustomerLookupAdapter(Environment environment, CircuitBreakerRegistry circuitBreakers) {
        this(() -> environment.getRequiredProperty("clients.customer.base-url"),
                restClient(environment.getRequiredProperty("clients.customer.connect-timeout", Duration.class),
                        environment.getRequiredProperty("clients.customer.read-timeout", Duration.class)),
                circuitBreakers.circuitBreaker(CIRCUIT_BREAKER));
    }

    CustomerLookupAdapter(Supplier<String> baseUrl, RestClient restClient, CircuitBreaker circuitBreaker) {
        this.baseUrl = baseUrl;
        this.restClient = restClient;
        this.circuitBreaker = circuitBreaker;
    }

    private static RestClient restClient(Duration connectTimeout, Duration readTimeout) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder().requestFactory(requestFactory).build();
    }

    @Override
    public boolean exists(UUID customerId) {
        try {
            return circuitBreaker.executeSupplier(() -> lookup(customerId));
        } catch (CallNotPermittedException exception) {
            throw new CustomerLookupFailedException("The customer service is failing; not calling it for now", exception);
        }
    }

    private boolean lookup(UUID customerId) {
        try {
            return Boolean.TRUE.equals(restClient.get()
                    .uri(baseUrl.get() + CUSTOMER_PATH, customerId)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().is2xxSuccessful()) {
                            return true;
                        }
                        if (response.getStatusCode().value() == 404) {
                            return false;
                        }
                        throw new CustomerLookupFailedException(
                                "The customer service answered " + response.getStatusCode().value());
                    }));
        } catch (RestClientException exception) {
            throw new CustomerLookupFailedException("The customer service did not answer", exception);
        }
    }
}
