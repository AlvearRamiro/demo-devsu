package com.devsu.demo.account.infrastructure.messaging.kafka.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import tools.jackson.core.JacksonException;

@Configuration(proxyBeanMethods = false)
class AccountKafkaConfiguration {

    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        DefaultErrorHandler handler = new DefaultErrorHandler();
        handler.addNotRetryableExceptions(JacksonException.class);
        return handler;
    }
}
