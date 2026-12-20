package com.devsu.demo.account.infrastructure.messaging.kafka.listener;

import com.devsu.demo.account.application.cqrs.command.DeactivateCustomerAccountsCommand;
import com.devsu.demo.account.application.usecase.AccountUseCases;
import com.devsu.demo.account.infrastructure.messaging.kafka.dto.CustomerDeactivatedMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class CustomerEventsListener {

    private final AccountUseCases accountUseCases;
    private final JsonMapper json;

    CustomerEventsListener(AccountUseCases accountUseCases, JsonMapper json) {
        this.accountUseCases = accountUseCases;
        this.json = json;
    }

    @KafkaListener(topics = "${messaging.topics.customer-deactivated}", groupId = "account")
    void onCustomerDeactivated(String payload) {
        CustomerDeactivatedMessage message = json.readValue(payload, CustomerDeactivatedMessage.class);
        accountUseCases.deactivateCustomerAccounts(new DeactivateCustomerAccountsCommand(message.customerId()));
    }
}
