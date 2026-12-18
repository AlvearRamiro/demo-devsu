package com.devsu.demo.account.infrastructure.customerapi;

import com.devsu.demo.account.application.exception.CustomerLookupFailedException;
import com.devsu.demo.account.application.port.out.CustomerLookupPort;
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

    private static final String CUSTOMER_PATH = "/api/v1/customers/{customerId}";

    private final Supplier<String> baseUrl;
    private final RestClient restClient;

    @Autowired
    CustomerLookupAdapter(Environment environment) {
        this(() -> environment.getRequiredProperty("clients.customer.base-url"),
                restClient(environment.getRequiredProperty("clients.customer.connect-timeout", Duration.class),
                        environment.getRequiredProperty("clients.customer.read-timeout", Duration.class)));
    }

    CustomerLookupAdapter(Supplier<String> baseUrl, RestClient restClient) {
        this.baseUrl = baseUrl;
        this.restClient = restClient;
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
