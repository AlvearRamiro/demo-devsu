package com.devsu.demo.customer.infrastructure.messaging.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration(proxyBeanMethods = false)
class CustomerTopicsConfiguration {

    @Bean
    NewTopic customerDeactivatedTopic(@Value("${messaging.topics.customer-deactivated}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }
}
